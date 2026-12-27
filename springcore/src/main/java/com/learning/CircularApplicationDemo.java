package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.learning.circular")
public class CircularApplicationDemo {

	public static void main(String[] args) {
		try (var context = new AnnotationConfigApplicationContext(CircularApplicationDemo.class)) {
			System.out.println("Spring context initialized");
		}
	}

}
