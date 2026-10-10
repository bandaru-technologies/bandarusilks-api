package com.bandarusilks.api.cart.service;

import com.bandarusilks.api.cart.dto.CartDto;
import com.bandarusilks.api.cart.dto.CartItemDto;
import com.bandarusilks.api.common.exception.ApiException;
import com.bandarusilks.api.cart.model.CartItem;
import com.bandarusilks.api.catalog.model.Product;
import com.bandarusilks.api.auth.model.User;
import com.bandarusilks.api.cart.repository.CartItemRepository;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartDto addItem(User user, Long productId, int quantity) {
        if (quantity < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        CartItem item = cartItemRepository.findByUserAndProductId(user, productId)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });
        int newQuantity = item.getQuantity() + quantity;
        ensureStock(product, newQuantity);
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
        return getCart(user);
    }

    @Transactional
    public CartDto updateItem(User user, Long productId, int quantity) {
        if (quantity < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1");
        }
        CartItem item = cartItemRepository.findByUserAndProductId(user, productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Item not in cart"));
        ensureStock(item.getProduct(), quantity);
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return getCart(user);
    }

    @Transactional
    public CartDto removeItem(User user, Long productId) {
        cartItemRepository.deleteByUserAndProductId(user, productId);
        return getCart(user);
    }

    @Transactional
    public void clear(User user) {
        cartItemRepository.deleteByUser(user);
    }

    public CartDto getCart(User user) {
        var items = cartItemRepository.findByUser(user).stream()
                .map(ci -> new CartItemDto(
                        ci.getProduct().getId(),
                        ci.getProduct().getName(),
                        ci.getProduct().getImageUrls().isEmpty() ? null : ci.getProduct().getImageUrls().get(0),
                        ci.getProduct().getPrice(),
                        ci.getQuantity(),
                        ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()))))
                .toList();
        BigDecimal subtotal = items.stream().map(CartItemDto::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDto(items, subtotal);
    }

    private void ensureStock(Product product, int requestedQuantity) {
        if (requestedQuantity > product.getStockQuantity()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only " + product.getStockQuantity() + " left in stock for " + product.getName());
        }
    }
}
