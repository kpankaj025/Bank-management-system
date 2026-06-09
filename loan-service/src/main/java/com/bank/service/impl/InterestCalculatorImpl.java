package com.bank.service.impl;

import java.util.Map;
import org.springframework.stereotype.Service;
import com.bank.entity.LoanType;
import com.bank.service.InterestCalculator;

@Service
public class InterestCalculatorImpl implements InterestCalculator {

    Map<LoanType, Double> interestRate = Map.of(LoanType.AGRICULTURAL_LOAN, 3.5, LoanType.BUSSINESS_LOAN, 5.5,
            LoanType.HOME_LOAN, 6.5, LoanType.EDUCATION_LOAN, 12.0);
    Map<LoanType, Double> penaltyRate = Map.of(LoanType.AGRICULTURAL_LOAN, 3.5, LoanType.BUSSINESS_LOAN, 9.5,
            LoanType.HOME_LOAN, 2.5, LoanType.EDUCATION_LOAN, 15.0);

    @Override
    public double getInterest(double loanAmount, LoanType type) {
        double iRate = interestRate.get(type);
        return loanAmount * iRate / 100;
    }

    @Override
    public double getpenalty(double amount, LoanType type) {
        double rate = penaltyRate.get(type);
        return amount * rate / 100;
    }

    @Override
    public double getInterestRate(LoanType type) {
        return interestRate.get(type);
    }

    @Override
    public double getPenaltyRate(LoanType type) {
        return penaltyRate.get(type);
    }

}
