package com.bandarusilks.api.orders.controller;

import com.bandarusilks.api.orders.dto.AdminOrderDto;
import com.bandarusilks.api.orders.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Customer orders for the admin portal. Secured with ROLE_ADMIN in SecurityConfig. */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public List<AdminOrderDto> findAll() {
        return orderService.findAllForAdmin();
    }
}
