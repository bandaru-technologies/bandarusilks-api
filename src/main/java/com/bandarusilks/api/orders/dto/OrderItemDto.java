package com.bandarusilks.api.orders.dto;

import java.math.BigDecimal;

public record OrderItemDto(Long productId, String productName, BigDecimal unitPrice, Integer quantity) {
}
