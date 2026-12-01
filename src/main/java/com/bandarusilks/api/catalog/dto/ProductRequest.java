package com.bandarusilks.api.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        String name,
        String description,
        String categorySlug,
        BigDecimal price,
        BigDecimal mrp,
        String fabric,
        String color,
        Integer stockQuantity,
        List<String> imageUrls,
        boolean featured) {
}
