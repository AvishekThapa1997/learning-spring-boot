package com.bank.dto;

import com.bank.entity.TransactionType;

import java.math.BigDecimal;

public record TransactionRecordDto(Long transactionId, BigDecimal transactionAmount, TransactionType transactionType,
		Long accountNumber, String userName) {
}
