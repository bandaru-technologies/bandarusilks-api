package com.bandarusilks.api.engage;

import com.bandarusilks.api.auth.service.CurrentUserService;
import com.bandarusilks.api.catalog.dto.ProductDto;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import com.bandarusilks.api.catalog.service.ProductService;
import com.bandarusilks.api.common.exception.ApiException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final CurrentUserService currentUser;

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductDto> list(Authentication auth) {
        return wishlistRepository.findByUserOrderByIdDesc(currentUser.resolve(auth)).stream()
                .map(w -> productService.toDto(w.getProduct())).toList();
    }

    @PutMapping("/{productId}")
    @Transactional
    public void add(@PathVariable Long productId, Authentication auth) {
        var user = currentUser.resolve(auth);
        if (wishlistRepository.findByUserAndProductId(user, productId).isPresent()) return;
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        var item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);
        wishlistRepository.save(item);
    }

    @DeleteMapping("/{productId}")
    @Transactional
    public void remove(@PathVariable Long productId, Authentication auth) {
        wishlistRepository.findByUserAndProductId(currentUser.resolve(auth), productId)
                .ifPresent(wishlistRepository::delete);
    }
}
