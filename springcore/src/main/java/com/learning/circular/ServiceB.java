package com.learning.circular;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceB {

	private ServiceA serviceA;

	@Autowired
	public void setServiceA(ServiceA serviceA) {
		this.serviceA = serviceA;
		System.out.println(this.serviceA);
		System.out.println("ServiceA injected into ServiceB");
	}

	public ServiceB() {
		System.out.println("ServiceB constructor called");
	}

}
