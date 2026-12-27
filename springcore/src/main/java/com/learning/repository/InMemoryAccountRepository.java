
package com.learning.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.learning.model.Account;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
@Profile("dev")
public class InMemoryAccountRepository implements AccountRepository {

	private final Map<Long, Account> accounts = new HashMap<>();

	public InMemoryAccountRepository() {
		System.out.println("InMemoryAccountRepository Constructor");
	}

	@Override
	public Optional<Account> findById(Long accountId) {
		return Optional.ofNullable(accounts.get(accountId));
	}

	@Override
	public void save(Account account) {
		accounts.put(account.getId(), account);
	}

	@PostConstruct
	public void initialize() {
		System.out.println("InMemoryAccountRepository initialized");
	}

	@PreDestroy
	public void destroy() {
		System.out.println("InMemoryAccountRepository destroyed");
	}

}
