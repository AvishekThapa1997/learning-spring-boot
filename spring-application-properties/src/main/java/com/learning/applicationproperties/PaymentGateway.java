package com.learning.applicationproperties;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaymentGateway {

	private final PaymentProperties paymentProperties;

	public void doPayment() {
		System.out.println(String.format("Payment done using gateway %s", paymentProperties.getGateway()));
	}

}
