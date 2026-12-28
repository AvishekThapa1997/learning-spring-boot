package com.learning.repository.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public abstract class BaseRepository implements IBaseRepository {

	@PersistenceContext
	protected EntityManager entityManager;

	@Override
	public void flush() {
		entityManager.flush();
	}

	@Override
	public void clear() {
		entityManager.clear();
	}

}
