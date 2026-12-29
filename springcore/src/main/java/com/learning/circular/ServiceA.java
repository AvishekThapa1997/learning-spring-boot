package com.learning.circular;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceA {

	private ServiceB serviceB;

	@Autowired
	public void setServiceB(ServiceB serviceB) {
		this.serviceB = serviceB;
		System.out.println(this.serviceB);
		System.out.println("ServiceB injected into ServiceA");
	}

	public ServiceA() {
		System.out.println("ServiceA constructor called");
	}

}
