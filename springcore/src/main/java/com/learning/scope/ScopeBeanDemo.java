package com.learning.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ScopeBeanDemo {

	public ScopeBeanDemo() {
		System.out.println("ScopeDemoBean instance created");
	}

}
