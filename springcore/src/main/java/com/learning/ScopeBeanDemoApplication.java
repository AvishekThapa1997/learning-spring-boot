package com.learning;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import com.learning.scope.ScopeBeanDemo;
import com.learning.scope.SingletonBean;

@Configuration
@ComponentScan(basePackages = "com.learning.scope")
public class ScopeBeanDemoApplication {

	public static void main(String[] args) {
		try (var context = new AnnotationConfigApplicationContext(ScopeBeanDemoApplication.class)) {

			SingletonBean singletonBean = context.getBean(SingletonBean.class);

			ScopeBeanDemo bean1 = singletonBean.getNewInstance();
			ScopeBeanDemo bean2 = singletonBean.getNewInstance();

			System.out.println("Same instance: " + (bean1 == bean2));
		}
	}

}
