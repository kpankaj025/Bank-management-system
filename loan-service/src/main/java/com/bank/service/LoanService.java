package com.bank.service;

import java.util.List;

import com.bank.dto.LoanDto;

public interface LoanService {

    LoanDto loanProceding(LoanDto loanDto);

    LoanDto getByAccountNumber(String accountNumber);

    List<LoanDto> getAllLoanRecords(String accountNumber);

    LoanDto updateByAccountNumber(LoanDto loanDto, String accountNumber);

    double getTotalPenalty(double amount, double penaltyRate);

}
