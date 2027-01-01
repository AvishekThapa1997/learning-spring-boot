package com.bank.service.bank;

import java.math.BigDecimal;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import com.bank.dto.TransactionRecordDto;
import com.bank.entity.Account;
import com.bank.entity.AccountTransaction;
import com.bank.entity.TransactionRecord;
import com.bank.entity.TransactionType;
import com.bank.exception.NoAccountFoundException;
import com.bank.repository.AccountRepository;
import com.bank.repository.AccountTransactionRepository;
import com.bank.repository.TransactionRecordRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BankServiceImpl implements IBankService {

	private final AccountRepository accountRepository;

	private final AccountTransactionRepository accountTransactionRepository;

	private final TransactionRecordRepository transactionRecordRepository;

	@Override
	@Transactional
	public void addMoney(Long accountNumber, BigDecimal amount) {
		Account account = accountRepository.findById(accountNumber)
			.orElseThrow(() -> new NoAccountFoundException(accountNumber));
		account.credit(amount);
	}

	@Override
	@Transactional
	public void transferMoney(Long fromAccountNumber, Long toAccountNumber, BigDecimal amount) {
		if (amount.compareTo(BigDecimal.ZERO) == 0) {
			throw new RuntimeException("Invalid amount");

		}
		Account sender = accountRepository.findById(fromAccountNumber)
			.orElseThrow(() -> new NoAccountFoundException(toAccountNumber));
		BigDecimal currentBalance = sender.getBalance();

		if (currentBalance.compareTo(amount) < 0) {
			throw new RuntimeException("Insufficient Balance");
		}
		Account receiver = accountRepository.findById(toAccountNumber)
			.orElseThrow(() -> new NoAccountFoundException(toAccountNumber));
		sender.debit(amount);
		receiver.credit(amount);
		TransactionRecord debitRecord = new TransactionRecord(sender, TransactionType.DEBIT);
		TransactionRecord creditRecord = new TransactionRecord(receiver, TransactionType.CREDIT);
		AccountTransaction accountTransaction = new AccountTransaction(amount);
		accountTransaction.addTransactionRecords(debitRecord, creditRecord);
		accountTransactionRepository.save(accountTransaction);
	}

	@Override
	public Slice<TransactionRecord> getTransactionsForAccount(String accountNumber) {
		throw new UnsupportedOperationException("TODO: Implement getTransactionsForAccount");
	}

	@Override
	public Slice<TransactionRecordDto> findTransactionRecordsByUserId(Long userId, Integer pageNumber) {
		Pageable pageable = PageRequest.of(0, 1);
		return transactionRecordRepository.findTransactionRecordsByUserId(userId, pageable);
	}

}
