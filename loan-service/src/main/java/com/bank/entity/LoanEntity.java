package com.bank.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(name = "loan")
public class LoanEntity {

    @Id
    private String id;

    private double loanAmount;

    @Enumerated(EnumType.STRING)
    private LoanType loanType;

    private double intrestRate;

    private int totalInstallment;

    private int installmentPaid;
    private int dueInstallment;
    private double penaltyRate;
    private double totalPenalty;

    private double recoveredAmount;
    private double totalAmount;

    private String accountNumber;

}
