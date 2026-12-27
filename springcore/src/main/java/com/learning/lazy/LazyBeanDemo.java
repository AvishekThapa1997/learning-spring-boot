package com.learning.lazy;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
@Lazy
public class LazyBeanDemo {

	public LazyBeanDemo() {
		System.out.println("LazyBean Demo Constructor called");
	}

	@PostConstruct
	public void initialize() {
		System.out.println("LazyBean intialized");
	}

	@PreDestroy
	public void destroy() {
		System.out.println("LazyBean destroyed");
	}

}
