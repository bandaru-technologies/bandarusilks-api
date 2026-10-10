package com.bandarusilks.api.cart.dto;

import java.math.BigDecimal;

public record CartItemDto(Long productId, String productName, String imageUrl, BigDecimal price, Integer quantity,
                           BigDecimal lineTotal) {
}
