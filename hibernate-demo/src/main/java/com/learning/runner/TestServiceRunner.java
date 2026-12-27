package com.learning.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.learning.aop.TestService;

@Component
public class TestServiceRunner implements CommandLineRunner {

	private final TestService testService;

	public TestServiceRunner(TestService testService) {
		this.testService = testService;
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("TEST SERVICE RUNNER" + testService);
	}

}
