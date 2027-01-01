package com.ecommerce.service;

import org.springframework.data.domain.Slice;

import com.ecommerce.dto.OrderFulfillmentAuditDto;

public interface OrderAuditService {

	Slice<OrderFulfillmentAuditDto> getOrderFulfillmentAudit(int pageNumber);

}
