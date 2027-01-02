package com.learning.authentication.exception;

import lombok.Getter;

@Getter
public class EmailAlreadyExistsException extends RuntimeException {

	private final String email;

	public EmailAlreadyExistsException(String email) {
		super(String.format("User already exists with email: %s", email));
		this.email = email;
	}

}
