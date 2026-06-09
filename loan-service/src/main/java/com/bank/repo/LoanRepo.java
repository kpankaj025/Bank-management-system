package com.bank.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.entity.LoanEntity;

public interface LoanRepo extends JpaRepository<LoanEntity, String> {

}
