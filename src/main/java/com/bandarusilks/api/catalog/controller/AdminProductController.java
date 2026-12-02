package com.bandarusilks.api.catalog.controller;

import com.bandarusilks.api.catalog.dto.ProductDto;
import com.bandarusilks.api.catalog.dto.ProductRequest;
import com.bandarusilks.api.catalog.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Product management for the admin portal. Secured with ROLE_ADMIN in SecurityConfig. */
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    public record StockRequest(Integer stockQuantity) {}

    @PutMapping("/{id}/stock")
    public ProductDto updateStock(@PathVariable Long id, @RequestBody StockRequest request) {
        return productService.updateStock(id, request.stockQuantity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
