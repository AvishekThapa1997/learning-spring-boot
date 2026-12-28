package com.learning.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {

	/* This is Advice Annotation + method */
	@Before("execution(com.learning.entity.Student com.learning.service.IStudentService.findById(Long))"
	/*
	 * This is called Point cut expression
	 */)
	public void logBeforeMethod() {

		System.out.println("Fetching student details");
	}

}
