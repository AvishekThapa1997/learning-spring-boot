package com.ecommerce.dto;

import java.math.BigDecimal;

/**
 * Optional Spring Data interface-based projection matching the Exercise 2 output columns.
 * Note: For native SQL, quote camelCase aliases (e.g. AS "userId") or match property names
 * case-insensitively without underscores so Spring Data maps every getter cleanly.
 */
public interface CustomerOrderSummaryProjection {
    Integer getUserId();
    String getCustomerEmail();
    Long getTotalOrders();
    BigDecimal getGrossOrderValue();
    Long getTotalUnitsOrdered();
    Long getTotalUnitsReturned();
    Long getDistinctProductsOrdered();
    Long getTotalMatchedPayments();
}
