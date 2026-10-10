package com.bandarusilks.api.orders.controller;

import com.bandarusilks.api.orders.dto.CreateOrderRequest;
import com.bandarusilks.api.orders.dto.CreateOrderResponse;
import com.bandarusilks.api.orders.dto.OrderDto;
import com.bandarusilks.api.orders.dto.VerifyPaymentRequest;
import com.bandarusilks.api.auth.service.CurrentUserService;
import com.bandarusilks.api.orders.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CurrentUserService currentUserService;

    @PostMapping
    public CreateOrderResponse create(Authentication authentication, @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(currentUserService.resolve(authentication), request);
    }

    @PostMapping("/verify")
    public OrderDto verify(Authentication authentication, @RequestBody VerifyPaymentRequest request) {
        return orderService.verifyPayment(currentUserService.resolve(authentication), request);
    }

    @GetMapping
    public List<OrderDto> findAll(Authentication authentication) {
        return orderService.findAll(currentUserService.resolve(authentication));
    }

    @GetMapping("/{id}")
    public OrderDto findOne(Authentication authentication, @PathVariable Long id) {
        return orderService.findOne(currentUserService.resolve(authentication), id);
    }
}
