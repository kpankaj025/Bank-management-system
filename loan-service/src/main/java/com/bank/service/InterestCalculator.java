package com.bank.service;

import com.bank.entity.LoanType;

public interface InterestCalculator {

    double getInterest(double loanAmount, LoanType type);

    double getpenalty(double amount, LoanType type);

    double getInterestRate(LoanType type);

    double getPenaltyRate(LoanType type);

}
