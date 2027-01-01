package com.ecommerce.mapper;

import com.ecommerce.dto.CustomerOrderSummaryDto;
import com.ecommerce.dto.CustomerOrderSummaryProjection;

public final class CustomerOrderSummaryMapper {

    private CustomerOrderSummaryMapper() {
    }

    public static CustomerOrderSummaryDto toDto(CustomerOrderSummaryProjection projection) {
        return new CustomerOrderSummaryDto(
                projection.getUserId(),
                projection.getCustomerEmail(),
                projection.getTotalOrders(),
                projection.getGrossOrderValue(),
                projection.getTotalUnitsOrdered(),
                projection.getTotalUnitsReturned(),
                projection.getDistinctProductsOrdered(),
                projection.getTotalMatchedPayments()
        );
    }
}
