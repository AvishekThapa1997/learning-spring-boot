
package com.learning;

import java.math.BigDecimal;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.learning.config.BankConfig;
import com.learning.model.Account;
import com.learning.repository.AccountRepository;
import com.learning.service.BankingService;

public class BankingApplication {

	public static void main(String[] args) {

		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(BankConfig.class);
		BankingService bankingService = context.getBean(BankingService.class);
		AccountRepository accountRepository = context.getBean(AccountRepository.class);
		// AccountRepository accountRepository2 =
		// context.getBean(AccountRepository.class);

		// System.out.println(accountRepository1 == accountRepository2);

		accountRepository.save(new Account(1L, "John", new BigDecimal("1000.00")));

		bankingService.deposit(1L, new BigDecimal("500.00"));

		System.out.println("Balance: " + bankingService.getBalance(1L));

		// Close Spring container
		context.close();

	}

}
