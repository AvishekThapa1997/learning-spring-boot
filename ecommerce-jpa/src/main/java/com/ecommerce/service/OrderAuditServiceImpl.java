package com.ecommerce.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.dto.OrderFulfillmentAuditDto;
import com.ecommerce.repository.OrderAuditRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderAuditServiceImpl implements OrderAuditService {

	private final OrderAuditRepository orderAuditRepository;

	@Override
	@Transactional(readOnly = true)
	public Slice<OrderFulfillmentAuditDto> getOrderFulfillmentAudit(int pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber, 20);
		return orderAuditRepository.generateOrderAuditFulfillment(pageable);

	}

}
