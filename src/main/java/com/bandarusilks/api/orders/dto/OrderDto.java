package com.bandarusilks.api.orders.dto;

import com.bandarusilks.api.orders.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(
        Long id,
        String orderNumber,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemDto> items,
        String shipFullName,
        String shipLine1,
        String shipLine2,
        String shipCity,
        String shipState,
        String shipPincode,
        Instant createdAt) {
}
