package com.ecommerce.service;

import com.ecommerce.dto.OrderFulfillmentAuditDto;

import java.util.List;

import org.springframework.data.domain.Slice;

public interface OrderAuditService {

	Slice<OrderFulfillmentAuditDto> getOrderFulfillmentAudit(int pageNumber);

}
