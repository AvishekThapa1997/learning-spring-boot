package com.bank.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {

	Slice<Account> findAllByUserId(Long userId, Pageable pageable);

}
