package com.bank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.dto.LoanDto;

@RestController
@RequestMapping("/api/v1/loan")
public class LoanController {

    @PostMapping
    public ResponseEntity<LoanDto> loanProcceding(@RequestBody LoanDto loanDto) {

        return null;
    }
}
