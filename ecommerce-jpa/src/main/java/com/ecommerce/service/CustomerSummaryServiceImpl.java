package com.ecommerce.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.CustomerOrderSummaryDto;
import com.ecommerce.mapper.CustomerOrderSummaryMapper;
import com.ecommerce.repository.CustomerSummaryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerSummaryServiceImpl implements CustomerSummaryService {

	private final CustomerSummaryRepository customerSummaryRepository;

	@Override
	@Transactional(readOnly = true)
	public Slice<CustomerOrderSummaryDto> getCustomerOrderSummary(int pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber, 20);
		return customerSummaryRepository.generateCustomerySummary(pageable).map(CustomerOrderSummaryMapper::toDto);
	}

}
