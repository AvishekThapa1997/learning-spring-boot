package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

@Configuration
@PropertySource("classpath:bank.properties")
public class EnvironmentExampleApplication {

	public static void main(String[] args) {
		try (var context = new AnnotationConfigApplicationContext(EnvironmentExampleApplication.class)) {
			Environment environment = context.getEnvironment();
			String initialBalance = environment.getProperty("bank.initial-balance");
			String currency = environment.getProperty("bank.currency");

			System.out.println("Initial Balance: " + initialBalance);
			System.out.println("Currency: " + currency);
		}
	}

}
