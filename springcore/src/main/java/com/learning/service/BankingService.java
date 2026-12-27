
package com.learning.service;

import com.learning.model.Account;
import com.learning.repository.AccountRepository;

import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BankingService {

	private final AccountRepository accountRepository;

	private final String currency;

	private final BigDecimal initialBalance;

	public BankingService(AccountRepository accountRepository, @Value("${bank.currency}") String currency,
			@Value("${bank.initial-balance}") BigDecimal initialBalance) {
		this.accountRepository = accountRepository;
		this.currency = currency;
		this.initialBalance = initialBalance;
	}

	public void deposit(Long accountId, BigDecimal amount) {
		Account account = accountRepository.findById(accountId)
			.orElseThrow(() -> new RuntimeException("Account not found"));

		account.deposit(amount);
	}

	public BigDecimal getBalance(Long accountId) {
		Account account = accountRepository.findById(accountId)
			.orElseThrow(() -> new RuntimeException("Account not found"));

		return account.getBalance();
	}

	@Override
	public String toString() {
		var template = """
					{
						"currency": "%s",
						"initialBalance":"%.2f"
					}
				""";
		return template.formatted(currency, initialBalance);
	}

	@PostConstruct
	public void initialize() {
		System.out.println(this);
	}

}
