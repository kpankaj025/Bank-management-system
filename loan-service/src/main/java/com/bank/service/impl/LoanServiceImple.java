package com.bank.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bank.dto.LoanDto;
import com.bank.entity.LoanEntity;
import com.bank.repo.LoanRepo;
import com.bank.service.InterestCalculator;
import com.bank.service.LoanService;
import com.bank.util.Helper;

@Service
public class LoanServiceImple implements LoanService {

    private final LoanRepo loanRepo;
    private final InterestCalculator interestCalculator;

    public LoanServiceImple(LoanRepo loanRepo, InterestCalculator interestCalculator) {
        this.loanRepo = loanRepo;
        this.interestCalculator = interestCalculator;
    }

    @Override
    public LoanDto loanProceding(LoanDto loanDto) {
        LoanEntity loan = new LoanEntity();
        loan.setId(Helper.generateId());
        loan.setAccountNumber(loanDto.getAccountNumber());
        loan.setLoanType(loanDto.getLoanType());
        loan.setLoanAmount(loanDto.getLoanAmount());
        loan.setIntrestRate(interestCalculator.getInterestRate(loanDto.getLoanType()));
        loan.setPenaltyRate(interestCalculator.getPenaltyRate(loanDto.getLoanType()));
        loan.setTotalInstallment(loanDto.getTotalInstallment());

        LoanEntity savedLoan = loanRepo.save(loan);

        return null;
    }

    @Override
    public LoanDto getByAccountNumber(String accountNumber) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getByAccountNumber'");
    }

    @Override
    public List<LoanDto> getAllLoanRecords(String accountNumber) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllLoanRecords'");
    }

    @Override
    public LoanDto updateByAccountNumber(LoanDto loanDto, String accountNumber) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateByAccountNumber'");
    }

    @Override
    public double getTotalPenalty(double amount, double penaltyRate) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTotalPenalty'");
    }

}
