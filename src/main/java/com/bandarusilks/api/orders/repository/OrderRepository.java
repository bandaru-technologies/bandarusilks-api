package com.bandarusilks.api.orders.repository;

import com.bandarusilks.api.orders.model.Order;
import com.bandarusilks.api.orders.model.OrderStatus;
import com.bandarusilks.api.auth.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    Optional<Order> findByIdAndUser(Long id, User user);

    List<Order> findByStatusNotOrderByCreatedAtDesc(OrderStatus status);

    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

    long countByStatusNot(OrderStatus status);

    long countByStatusNotAndCreatedAtGreaterThanEqual(OrderStatus status, java.time.Instant from);
}
