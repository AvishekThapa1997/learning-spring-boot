package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.learning.repository")
public class ProfileExampleApplication {

	public static void main(String[] args) {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();) {
			context.getEnvironment().setActiveProfiles("prod");
			context.register(ProfileExampleApplication.class);
			context.refresh();
		}
	}

}
