package com.bank.exception;

import jakarta.persistence.EntityNotFoundException;

public class NoAccountFoundException extends EntityNotFoundException {

	@SuppressWarnings("unused")
	private final Long accountNumber;

	public NoAccountFoundException(Long accountNumber) {
		super(String.format("No Account found with : %d", accountNumber));
		this.accountNumber = accountNumber;
	}

}
