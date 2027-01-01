package com.bank.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
public class AccountTransaction extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long Id;

	@Column(nullable = false, name = "transaction_amount")
	@NonNull
	private BigDecimal transactionAmount;

	@OneToMany(mappedBy = "accountTransaction", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
	@NonNull
	private List<TransactionRecord> transactionRecords = new ArrayList<>();

	public void addTransactionRecords(TransactionRecord... transactionRecords) {
		List<TransactionRecord> transactionRecordsList = List.of(transactionRecords);
		setTransactionRecords(transactionRecordsList);
		transactionRecordsList.forEach((record) -> record.setAccountTransaction(this));
	}

}
