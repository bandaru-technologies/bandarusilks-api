package com.bandarusilks.api.engage;

import com.bandarusilks.api.auth.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUserOrderByIdDesc(User user);
    Optional<WishlistItem> findByUserAndProductId(User user, Long productId);
}
