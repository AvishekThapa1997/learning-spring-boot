package com.ecommerce.service;

import org.springframework.data.domain.Slice;

import com.ecommerce.dto.CustomerOrderSummaryDto;

public interface CustomerSummaryService {

	Slice<CustomerOrderSummaryDto> getCustomerOrderSummary(int pageNumber);

}
