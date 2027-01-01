package com.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.entity.AccountTransaction;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {

}
