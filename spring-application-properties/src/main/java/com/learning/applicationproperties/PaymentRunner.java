package com.learning.applicationproperties;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PaymentRunner implements ApplicationRunner {

	private final PaymentGateway paymentGateway;

	@Override
	public void run(ApplicationArguments args) throws Exception {
		paymentGateway.doPayment();
	}

}
