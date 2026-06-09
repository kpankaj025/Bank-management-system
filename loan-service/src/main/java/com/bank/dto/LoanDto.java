package com.bank.dto;

import com.bank.entity.LoanType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LoanDto {

    private Double loanAmount;
    private LoanType loanType;

    private Double intrestRate;

    private int totalInstallment;

    private int installmentPaid;

    private Double recoveredAmount;

    private String accountNumber;
}
