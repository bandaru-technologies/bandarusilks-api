package com.bandarusilks.api.cart.repository;

import com.bandarusilks.api.cart.model.CartItem;
import com.bandarusilks.api.auth.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndProductId(User user, Long productId);

    void deleteByUserAndProductId(User user, Long productId);

    void deleteByUser(User user);
}
