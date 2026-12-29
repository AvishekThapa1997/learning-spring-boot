package com.learning.lazy;

import org.springframework.stereotype.Service;

@Service
public class LazyDemoService {

	private final LazyBeanDemo lazyBeanDemo;

	public LazyDemoService(LazyBeanDemo lazyBeanDemo) {
		this.lazyBeanDemo = lazyBeanDemo;
		System.out.println(this.lazyBeanDemo);
		System.out.println("LazyDemoService constructor called");
	}

}
