package com.bank.service.impl;

import java.util.Date;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.bank.config.Constants;
import com.bank.dto.AccountDto;
import com.bank.dto.EmailDto;
import com.bank.dto.FileData;
import com.bank.dto.RegistrationDto;
import com.bank.entity.Account;
import com.bank.entity.enums.AccountType;
import com.bank.entity.enums.UserRole;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.AccountRepo;
import com.bank.service.AccountService;
import com.bank.service.FileUpload;
import com.bank.util.Helper;

import lombok.RequiredArgsConstructor;

@Service
public class AccountServiceImpl implements AccountService {

        private final OtpService otpService;
        private final PasswordEncoder passwordEncoder;
        private final FileUpload fileUpload;
        private final AccountNumberGenerator accountNumberGenerator;
        private final StreamBridge streamBridge;
        private final AccountRepo accountRepo;
        private final ModelMapper modelMapper;

        public AccountServiceImpl(
                        PasswordEncoder passwordEncoder,
                        FileUpload fileUpload,
                        AccountNumberGenerator accountNumberGenerator,
                        StreamBridge streamBridge,
                        AccountRepo accountRepo,
                        ModelMapper modelMapper, OtpService otpService) {

                this.passwordEncoder = passwordEncoder;
                this.fileUpload = fileUpload;
                this.accountNumberGenerator = accountNumberGenerator;
                this.streamBridge = streamBridge;
                this.accountRepo = accountRepo;
                this.modelMapper = modelMapper;
                this.otpService = otpService;
        }

        @Override
        // @CacheEvict(value = "accounts", key = "'allAccounts'")
        public RegistrationDto registerAccount(RegistrationDto registrationDto) {

                Account account = new Account();

                account.setId(Helper.generateId());
                account.setFirstName(registrationDto.getFirstName());
                account.setLastName(registrationDto.getLastName());
                account.setEmail(registrationDto.getEmail());
                account.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
                account.setAccountNumber(accountNumberGenerator.generateAccountNumber());
                account.setRole(UserRole.ROLE_CUSTOMER);
                account.setUserName(
                                registrationDto.getEmail().substring(0, registrationDto.getEmail().lastIndexOf("@")));

                otpService.sendOtp(registrationDto.getEmail());

                Account savedAccount = accountRepo.save(account);
                registrationDto.setUserName(savedAccount.getUserName());

                EmailDto emailDto = new EmailDto(
                                savedAccount.getEmail(),
                                "Account Created",
                                "Your account has been created successfully with Account Number: "
                                                + savedAccount.getAccountNumber());

                Message<EmailDto> message = MessageBuilder
                                .withPayload(emailDto)
                                .build();

                streamBridge.send("emailProducer-out-0", message);

                return registrationDto;
        }

        @Override
        // @CacheEvict(value = "accounts", key = "'allAccounts'")
        public AccountDto createAccount(AccountDto accountDto) {

                Account acc = modelMapper.map(accountDto, Account.class);

                acc.setId(Helper.generateId());
                acc.setAccountNumber(accountNumberGenerator.generateAccountNumber());

                Account savedAcc = accountRepo.save(acc);

                EmailDto emailDto = new EmailDto(
                                savedAcc.getEmail(),
                                "Account Created",
                                "Your account has been created successfully with ID: "
                                                + savedAcc.getId());

                Message<EmailDto> message = MessageBuilder
                                .withPayload(emailDto)
                                .build();

                streamBridge.send("emailProducer-out-0", message);

                return modelMapper.map(savedAcc, AccountDto.class);
        }

        @Override
        // @Cacheable(value = "accounts", key = "#accountId")
        public AccountDto getAccountById(String accountId) {

                System.out.println("Fetching account from DB");

                Account acc = accountRepo.findById(accountId)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @CachePut(value = "accounts", key = "#accountId")
        // @CacheEvict(value = "accounts", key = "'allAccounts'")
        public AccountDto updateAccount(String accountId, AccountDto accountDto) {

                Account existingAcc = accountRepo.findById(accountId)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                existingAcc.setAddharNumber(accountDto.getAddharNumber());
                existingAcc.setPanNumber(accountDto.getPanNumber());
                existingAcc.setUserName(accountDto.getUserName());
                existingAcc.setGender(accountDto.getGender());
                existingAcc.setAddress(accountDto.getAddress());
                existingAcc.setDateOfBirth(accountDto.getDateOfBirth());
                existingAcc.setPhoneNumber(accountDto.getPhoneNumber());

                Account savedAcc = accountRepo.save(existingAcc);

                return modelMapper.map(savedAcc, AccountDto.class);
        }

        @Override
        /**
         * @Caching(evict = {
         * @CacheEvict(value = "accounts", key = "#id"),
         * @CacheEvict(value = "accounts", key = "'allAccounts'")
         *                   })
         */
        public void deleteAccount(String id) {

                Account acc = accountRepo.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                accountRepo.delete(acc);
        }

        @Override
        // @Cacheable(value = "accounts", key = "'allAccounts'")
        public List<AccountDto> getAllAccounts() {

                System.out.println("Fetching all accounts from DB");

                List<Account> accounts = accountRepo.findAll();

                return accounts.stream()
                                .map(acc -> modelMapper.map(acc, AccountDto.class))
                                .toList();
        }

        @Override
        public List<AccountDto> getAccountsByAccountType(AccountType accountType) {

                List<Account> accounts = accountRepo.findByAccountType(accountType);

                return accounts.stream()
                                .map(acc -> modelMapper.map(acc, AccountDto.class))
                                .toList();
        }

        @Override
        // @Cacheable(value = "accounts", key = "#email")
        public AccountDto getAccountByEmail(String email) {

                Account acc = accountRepo.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @Cacheable(value = "accounts", key = "#userName")
        public AccountDto getAccountByUserName(String userName) {

                Account acc = accountRepo.findByUserName(userName)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @Cacheable(value = "accounts", key = "#phoneNumber")
        public AccountDto getAccountByPhoneNumber(String phoneNumber) {

                Account acc = accountRepo.findByPhoneNumber(phoneNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @Cacheable(value = "accounts", key = "#addharNumber")
        public AccountDto getAccountByAddharNumber(String addharNumber) {

                Account acc = accountRepo.findByAddharNumber(addharNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @Cacheable(value = "accounts", key = "#panNumber")
        public AccountDto getAccountByPanNumber(String panNumber) {

                Account acc = accountRepo.findByPanNumber(panNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        public List<AccountDto> getAccountsByFirstNameAndLastName(
                        String firstName,
                        String lastName) {

                List<Account> accounts = accountRepo
                                .findByFirstNameAndLastName(firstName, lastName);

                return accounts.stream()
                                .map(acc -> modelMapper.map(acc, AccountDto.class))
                                .toList();
        }

        @Override
        // @Cacheable(value = "accounts", key = "#accountNumber")
        public AccountDto getAccountByAccountNumber(String accountNumber) {

                Account acc = accountRepo.findByAccountNumber(accountNumber);

                if (acc == null) {
                        throw new ResourceNotFoundException("Account not found");
                }

                return modelMapper.map(acc, AccountDto.class);
        }

        @Override
        // @CachePut(value = "accounts", key = "#id")
        // @CacheEvict(value = "accounts", key = "'allAccounts'")
        public AccountDto uploadProfile(String id, MultipartFile file) throws Exception {

                String fileName = file.getOriginalFilename();

                String fileExtension = fileName.substring(fileName.lastIndexOf("."));

                String newFileName = new Date().getTime() + fileExtension;

                FileData fileData = fileUpload.uplaodFile(
                                file,
                                Constants.PROFILE_PATH + newFileName);

                Account acc = accountRepo.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                acc.setProfileImageUrl(fileData.getFileName());

                Account savedAcc = accountRepo.save(acc);

                return modelMapper.map(savedAcc, AccountDto.class);
        }

        @Override
        public Resource getProfilePic(String id) throws Exception {

                Account acc = accountRepo.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

                String path = acc.getProfileImageUrl();

                return fileUpload.loadFile(Constants.PROFILE_PATH + path);
        }

        @Override
        public Page<AccountDto> getFilteredAccount(Pageable pageable) {

                Page<Account> page = accountRepo.findAll(pageable);

                return page.map(acc -> modelMapper.map(acc, AccountDto.class));
        }
}