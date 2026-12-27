package com.learning.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "com.learning")
@PropertySource("classpath:bank.properties")
public class BankConfig {

	// @Bean
	// public BankingService bankingService(AccountRepository accountRepository) {
	// return new BankingService(accountRepository);
	// }

	// @Bean
	// public BankingService bankingService() {
	// return new BankingService(accountRepository());
	// }

}
