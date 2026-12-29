package com.learning.repository.common;

import java.util.List;
import java.util.Optional;

public interface IBaseRepository<E, U> {

	void save(E e);

	void remove(E e);

	Optional<E> findById(U id, Class<E> entityClass);

	Optional<List<E>> findAll(Class<E> entityClass);

}