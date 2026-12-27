package com.learning.repository;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.learning.model.Account;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
@Profile("prod")
public class DatabaseAccountRepository implements AccountRepository {

	public DatabaseAccountRepository() {
		System.out.println("DatabaseAccountRepository Initialized");
	}

	@Override
	public Optional<Account> findById(Long accountId) {
		return Optional.empty();
	}

	@Override
	public void save(Account account) {
		System.out.println("Saving account to database repository");
	}

	@PostConstruct
	public void initialize() {
		System.out.println("DatabaseAccountRepository Initialized");
	}

	@PreDestroy
	public void destroy() {
		System.out.println("DatabaseAccountRepository Destroyed");
	}

}