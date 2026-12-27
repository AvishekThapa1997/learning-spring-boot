package com.learning.scope;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class SingletonBean {

	private final ObjectProvider<ScopeBeanDemo> scopeDemoBeanProvider;

	public SingletonBean(ObjectProvider<ScopeBeanDemo> scopeDemoBeanProvider) {
		this.scopeDemoBeanProvider = scopeDemoBeanProvider;
	}

	public ScopeBeanDemo getNewInstance() {
		return scopeDemoBeanProvider.getObject();
	}

}
