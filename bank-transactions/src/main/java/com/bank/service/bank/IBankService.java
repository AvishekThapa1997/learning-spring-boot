package com.bank.service.bank;

import java.math.BigDecimal;

import org.springframework.data.domain.Slice;

import com.bank.dto.TransactionRecordDto;
import com.bank.entity.TransactionRecord;

public interface IBankService {

	void addMoney(Long accountNumber, BigDecimal amount);

	void transferMoney(Long fromAccountNumber, Long toAccountNumber, BigDecimal amount);

	Slice<TransactionRecord> getTransactionsForAccount(String accountNumber);

	Slice<TransactionRecordDto> findTransactionRecordsByUserId(Long userId, Integer pageNumber);

}
