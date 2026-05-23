package com.bank.service.impl;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.bank.dto.OtpEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, OtpEvent> kafkaTemplate;

    private static final String TOPIC = "otp-topic";

    public void sendOtp(String email) {
        String otp = generateOtp();

        redisTemplate.opsForValue().set(email, otp, 10, TimeUnit.MINUTES);

        OtpEvent event = OtpEvent.builder().email(email).otp(otp).build();

        kafkaTemplate.send(TOPIC, event);
    }

    public boolean validateOtp(String email, String otp) {

        System.out.println("fetching otp from redis....................");
        Object storedOtp = redisTemplate.opsForValue().get(email);

        if (storedOtp == null) {
            throw new RuntimeException("no otp found");
        }

        boolean isValid = storedOtp.toString().equals(otp);

        if (isValid) {
            redisTemplate.delete(email);
        }
        return isValid;
    }

    private String generateOtp() {
        Random random = new Random();
        int otp = 1000 + random.nextInt(9000000);
        return String.valueOf(otp);
    }

}
