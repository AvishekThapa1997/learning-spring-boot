package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import com.learning.lazy.LazyBeanDemo;

@Configuration
@ComponentScan(basePackages = "com.learning.lazy")
public class LazyBeanDemoApplication {

	public static void main(String[] args) {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				LazyBeanDemoApplication.class)) {
			System.out.println("Spring context initialized");
			// LazyBeanDemo lazyBeanDemo = context.getBean(LazyBeanDemo.class);
		}
	}

}
