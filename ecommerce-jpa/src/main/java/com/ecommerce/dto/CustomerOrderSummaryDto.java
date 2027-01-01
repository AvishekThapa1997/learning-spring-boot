package com.ecommerce.dto;

import java.math.BigDecimal;

public record CustomerOrderSummaryDto(
        Integer userId,
        String customerEmail,
        Long totalOrders,
        BigDecimal grossOrderValue,
        Long totalUnitsOrdered,
        Long totalUnitsReturned,
        Long distinctProductsOrdered,
        Long totalMatchedPayments
) {
}
