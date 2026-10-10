package com.bandarusilks.api.catalog.service;

import com.bandarusilks.api.catalog.dto.ProductDto;
import com.bandarusilks.api.common.exception.ApiException;
import com.bandarusilks.api.catalog.model.Product;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<ProductDto> search(String categorySlug, String search, int page, int size, String sort) {
        Sort sortOrder = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "newest" -> Sort.by("createdAt").descending();
            default -> Sort.by("id").ascending();
        };
        PageRequest pageRequest = PageRequest.of(page, size, sortOrder);
        return productRepository.search(blankToNull(categorySlug), blankToNull(search), pageRequest)
                .map(this::toDto);
    }

    public List<ProductDto> findFeatured() {
        return productRepository.findByFeaturedTrue().stream().map(this::toDto).toList();
    }

    public ProductDto findBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .map(this::toDto)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + slug));
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private ProductDto toDto(Product p) {
        return new ProductDto(
                p.getId(),
                p.getSlug(),
                p.getName(),
                p.getDescription(),
                p.getCategory() != null ? p.getCategory().getName() : null,
                p.getCategory() != null ? p.getCategory().getSlug() : null,
                p.getPrice(),
                p.getMrp(),
                p.getFabric(),
                p.getColor(),
                p.getStockQuantity(),
                p.getImageUrls(),
                p.isFeatured());
    }
}
