package com.learning.repository.common;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public abstract class BaseRepository<E, U> implements IBaseRepository<E, U> {

	@PersistenceContext
	protected EntityManager entityManager;

	@Override
	public void save(E e) {
		entityManager.persist(e);
	}

	@Override
	public void remove(E e) {
		entityManager.remove(e);
	}

	@Override
	public Optional<E> findById(U id, Class<E> entityClass) {
		return Optional.ofNullable(entityManager.find(entityClass, id));
	}

	@Override
	public Optional<List<E>> findAll(Class<E> entityClass) {
		String query = String.format("SELECT e FROM %s e", entityClass.getSimpleName());
		return Optional.ofNullable(entityManager.createQuery(query, entityClass).getResultList());
	}

	public void flush() {
		entityManager.flush();
	}

	public void clear() {
		entityManager.clear();
	}

}
