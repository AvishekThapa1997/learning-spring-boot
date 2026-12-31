package com.ecommerce.dto;

import java.math.BigDecimal;

public record OrderFulfillmentAuditDto(
        Integer orderId,
        String customerEmail,
        String orderStatus,
        BigDecimal orderTotal,
        Integer paymentId,
        BigDecimal paymentAmount,
        String shipmentTrackingNumber,
        Integer orderItemId,
        String productSku,
        Integer orderedQty,
        Integer returnId,
        Integer returnedQty
) {
}
