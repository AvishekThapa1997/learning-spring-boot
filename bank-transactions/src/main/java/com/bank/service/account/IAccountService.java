package com.bank.service.account;

import java.math.BigDecimal;

import org.springframework.data.domain.Slice;

import com.bank.entity.Account;
import com.bank.entity.User;

public interface IAccountService {

	void createAccount(User user, BigDecimal initialBalance);

	Slice<Account> findAllByUserId(Long userId, Integer pageNumber);

}
