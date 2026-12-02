package com.bandarusilks.api.orders.controller;

import com.bandarusilks.api.auth.repository.UserRepository;
import com.bandarusilks.api.catalog.model.Product;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import com.bandarusilks.api.orders.model.OrderStatus;
import com.bandarusilks.api.orders.repository.OrderRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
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

    public record DaySales(String date, long orders, BigDecimal revenue) {}

    public record Stats(long totalOrders, long todayOrders, long totalProducts, long totalUsers,
                        long lowStockCount, List<LowStockItem> lowStock,
                        BigDecimal totalRevenue, BigDecimal todayRevenue, List<DaySales> dailySales) {}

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
        var zone = ZoneId.of("Asia/Kolkata");
        var today = LocalDate.now(zone);
        var paid = orderRepository.findByStatusNotOrderByCreatedAtDesc(OrderStatus.CREATED).stream()
                .filter(o -> o.getStatus() != OrderStatus.PAYMENT_FAILED && o.getStatus() != OrderStatus.CANCELLED)
                .toList();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal todayRev = BigDecimal.ZERO;
        var perDayRev = new java.util.HashMap<LocalDate, BigDecimal>();
        var perDayCount = new java.util.HashMap<LocalDate, Long>();
        for (var o : paid) {
            LocalDate d = o.getCreatedAt().atZone(zone).toLocalDate();
            total = total.add(o.getTotalAmount());
            if (d.equals(today)) todayRev = todayRev.add(o.getTotalAmount());
            perDayRev.merge(d, o.getTotalAmount(), BigDecimal::add);
            perDayCount.merge(d, 1L, Long::sum);
        }
        List<DaySales> daily = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            daily.add(new DaySales(d.toString(), perDayCount.getOrDefault(d, 0L),
                    perDayRev.getOrDefault(d, BigDecimal.ZERO)));
        }
        return new Stats(
                orderRepository.countByStatusNot(OrderStatus.CREATED),
                orderRepository.countByStatusNotAndCreatedAtGreaterThanEqual(OrderStatus.CREATED, startOfDay),
                productRepository.count(),
                userRepository.count(),
                low.size(), low, total, todayRev, daily);
    }
}
