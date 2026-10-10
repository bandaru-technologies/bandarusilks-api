package com.bandarusilks.api.cart.controller;

import com.bandarusilks.api.cart.dto.AddCartItemRequest;
import com.bandarusilks.api.cart.dto.CartDto;
import com.bandarusilks.api.cart.dto.UpdateCartItemRequest;
import com.bandarusilks.api.cart.service.CartService;
import com.bandarusilks.api.auth.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public CartDto getCart(Authentication authentication) {
        return cartService.getCart(currentUserService.resolve(authentication));
    }

    @PostMapping("/items")
    public CartDto addItem(Authentication authentication, @RequestBody AddCartItemRequest request) {
        return cartService.addItem(currentUserService.resolve(authentication), request.productId(), request.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartDto updateItem(Authentication authentication, @PathVariable Long productId,
                               @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItem(currentUserService.resolve(authentication), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartDto removeItem(Authentication authentication, @PathVariable Long productId) {
        return cartService.removeItem(currentUserService.resolve(authentication), productId);
    }

    @DeleteMapping
    public void clear(Authentication authentication) {
        cartService.clear(currentUserService.resolve(authentication));
    }
}
