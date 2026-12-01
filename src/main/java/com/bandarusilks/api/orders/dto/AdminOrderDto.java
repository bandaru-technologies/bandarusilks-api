package com.bandarusilks.api.orders.dto;

import com.bandarusilks.api.orders.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AdminOrderDto(
        Long id,
        String orderNumber,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemDto> items,
        String customerUsername,
        String shipFullName,
        String shipPhone,
        String shipLine1,
        String shipLine2,
        String shipCity,
        String shipState,
        String shipPincode,
        String razorpayPaymentId,
        Instant createdAt) {
}
