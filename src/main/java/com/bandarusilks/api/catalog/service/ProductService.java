package com.bandarusilks.api.catalog.service;

import com.bandarusilks.api.catalog.dto.ProductDto;
import com.bandarusilks.api.catalog.dto.ProductRequest;
import com.bandarusilks.api.catalog.repository.CategoryRepository;
import java.text.Normalizer;
import java.util.ArrayList;
import org.springframework.dao.DataIntegrityViolationException;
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
    private final CategoryRepository categoryRepository;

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

    public ProductDto create(ProductRequest r) {
        Product p = new Product();
        p.setSlug(uniqueSlug(r.name()));
        apply(p, r);
        return toDto(productRepository.save(p));
    }

    public ProductDto update(Long id, ProductRequest r) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + id));
        apply(p, r);
        return toDto(productRepository.save(p));
    }

    public ProductDto updateStock(Long id, Integer stock) {
        if (stock == null || stock < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Stock must be 0 or more");
        }
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + id));
        p.setStockQuantity(stock);
        return toDto(productRepository.save(p));
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
        try {
            productRepository.deleteById(id);
            productRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Product is part of existing orders/carts; set its stock to 0 instead.");
        }
    }

    private void apply(Product p, ProductRequest r) {
        if (r.name() == null || r.name().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (r.price() == null || r.price().signum() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Price must be greater than 0");
        }
        if (r.stockQuantity() == null || r.stockQuantity() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Stock must be 0 or more");
        }
        p.setName(r.name().trim());
        p.setDescription(blankToNull(r.description()));
        p.setPrice(r.price());
        p.setMrp(r.mrp());
        p.setFabric(blankToNull(r.fabric()));
        p.setColor(blankToNull(r.color()));
        p.setStockQuantity(r.stockQuantity());
        p.setFeatured(r.featured());
        p.setImageUrls(r.imageUrls() == null ? new ArrayList<>()
                : new ArrayList<>(r.imageUrls().stream().map(String::trim).filter(u -> !u.isEmpty()).toList()));
        String cat = blankToNull(r.categorySlug());
        p.setCategory(cat == null ? null : categoryRepository.findBySlug(cat)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown category: " + cat)));
    }

    private String uniqueSlug(String name) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isEmpty()) base = "product";
        String slug = base;
        int i = 2;
        while (productRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + i++;
        }
        return slug;
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    public ProductDto toDto(Product p) {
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
