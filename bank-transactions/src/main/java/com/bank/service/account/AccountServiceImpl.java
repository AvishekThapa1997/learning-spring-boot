package com.bank.service.account;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements IAccountService {

	private final AccountRepository accountRepository;

	@Override
	@Transactional
	public void createAccount(User user, BigDecimal initialBalance) {
		Account newAccount = new Account(initialBalance);
		newAccount.setUser(user);
		accountRepository.save(newAccount);
	}

	@Override
	public Slice<Account> findAllByUserId(Long userId, Integer pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber, 20);
		return accountRepository.findAllByUserId(userId, pageable);
	}

}
