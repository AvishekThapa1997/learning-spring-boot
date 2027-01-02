package com.learning.applicationproperties;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class RunnerConfig {

	private final PaymentGateway paymentGateway;

	@Bean
	// @Order(1)
	public ApplicationRunner applicationRunner() {

		return (args) -> {
			System.out.println("FROM APPLICATION RUNNER");
			paymentGateway.doPayment();
		};
	}

	@Bean
	// @Order(2)
	public CommandLineRunner commandLineRunner() {
		return (args) -> {
			System.out.println("FROM COMMAND LINE RUNNER");
			paymentGateway.doPayment();
		};
	}

}
