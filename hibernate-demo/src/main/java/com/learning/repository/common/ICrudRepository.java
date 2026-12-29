package com.learning.repository.common;

import java.util.List;
import java.util.Optional;

public interface ICrudRepository<E, U> {

	void save(E e);

	void remove(E e);

	Optional<E> findById(U id);

	Optional<List<E>> findAll();

	void flush();

	void clear();

}
