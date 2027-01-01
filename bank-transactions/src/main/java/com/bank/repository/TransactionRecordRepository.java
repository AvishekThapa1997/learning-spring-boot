package com.bank.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.bank.dto.TransactionRecordDto;
import com.bank.entity.TransactionRecord;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {

	@Query("""
			    SELECT new com.bank.dto.TransactionRecordDto(
			        at.id,
			        at.transactionAmount,
			        tr.transactionType,
			        a.number,
			        u.name)
			    FROM
			        User u
			    JOIN
			        u.accounts a
			    JOIN
			        a.transactionRecords tr
			    JOIN
			        tr.accountTransaction at
			    WHERE
			        u.id = :userId
			    ORDER BY at.transactionAmount
			""")
	Slice<TransactionRecordDto> findTransactionRecordsByUserId(Long userId, Pageable pageable);

}
