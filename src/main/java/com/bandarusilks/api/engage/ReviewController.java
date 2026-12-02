package com.bandarusilks.api.engage;

import com.bandarusilks.api.auth.service.CurrentUserService;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import com.bandarusilks.api.common.exception.ApiException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products/{slug}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    public record ReviewDto(Long id, String author, int rating, String comment, java.time.Instant createdAt) {}
    public record ReviewSummary(double average, int count, List<ReviewDto> reviews) {}
    public record ReviewRequest(int rating, String comment) {}

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUser;

    @GetMapping
    @Transactional(readOnly = true)
    public ReviewSummary list(@PathVariable String slug) {
        var product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        var reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(product.getId());
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
        return new ReviewSummary(Math.round(avg * 10) / 10.0, reviews.size(),
                reviews.stream().map(r -> new ReviewDto(r.getId(), r.getUser().getUsername(),
                        r.getRating(), r.getComment(), r.getCreatedAt())).toList());
    }

    @PostMapping
    @Transactional
    public ReviewSummary submit(@PathVariable String slug, @RequestBody ReviewRequest req, Authentication auth) {
        if (req.rating() < 1 || req.rating() > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }
        var user = currentUser.resolve(auth);
        var product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        var review = reviewRepository.findByUserAndProductId(user, product.getId()).orElseGet(Review::new);
        review.setUser(user);
        review.setProduct(product);
        review.setRating(req.rating());
        String c = req.comment() == null ? null : req.comment().trim();
        review.setComment(c == null || c.isEmpty() ? null : c.substring(0, Math.min(c.length(), 1000)));
        review.setCreatedAt(java.time.Instant.now());
        reviewRepository.save(review);
        return list(slug);
    }
}
