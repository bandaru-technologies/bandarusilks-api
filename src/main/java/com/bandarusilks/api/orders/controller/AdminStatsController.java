package com.bandarusilks.api.orders.controller;

import com.bandarusilks.api.auth.repository.UserRepository;
import com.bandarusilks.api.catalog.model.Product;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import com.bandarusilks.api.orders.model.OrderStatus;
import com.bandarusilks.api.orders.repository.OrderRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Dashboard numbers for the admin portal. Secured with ROLE_ADMIN in SecurityConfig. */
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private static final int LOW_STOCK = 5;

    public record LowStockItem(Long id, String name, Integer stockQuantity) {}

    public record Stats(long totalOrders, long todayOrders, long totalProducts, long totalUsers,
                        long lowStockCount, List<LowStockItem> lowStock) {}

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Stats stats() {
        var startOfDay = LocalDate.now(ZoneId.of("Asia/Kolkata")).atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant();
        List<LowStockItem> low = productRepository
                .findByStockQuantityLessThanOrderByStockQuantityAsc(LOW_STOCK).stream()
                .map((Product p) -> new LowStockItem(p.getId(), p.getName(), p.getStockQuantity()))
                .toList();
        return new Stats(
                orderRepository.countByStatusNot(OrderStatus.CREATED),
                orderRepository.countByStatusNotAndCreatedAtGreaterThanEqual(OrderStatus.CREATED, startOfDay),
                productRepository.count(),
                userRepository.count(),
                low.size(), low);
    }
}
