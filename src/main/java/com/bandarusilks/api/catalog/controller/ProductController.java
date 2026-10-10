package com.bandarusilks.api.catalog.controller;

import com.bandarusilks.api.catalog.dto.ProductDto;
import com.bandarusilks.api.catalog.service.ProductService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public Page<ProductDto> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String sort) {
        return productService.search(category, search, page, size, sort);
    }

    @GetMapping("/featured")
    public List<ProductDto> featured() {
        return productService.findFeatured();
    }

    @GetMapping("/{slug}")
    public ProductDto findBySlug(@PathVariable String slug) {
        return productService.findBySlug(slug);
    }
}
