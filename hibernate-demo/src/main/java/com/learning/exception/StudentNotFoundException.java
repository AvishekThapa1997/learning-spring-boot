package com.learning.exception;

import jakarta.persistence.EntityNotFoundException;

public class StudentNotFoundException extends EntityNotFoundException {

	public final Long id;

	public StudentNotFoundException(Long id) {
		super(String.format("Student not found with id: %d", id));
		this.id = id;
	}

}
