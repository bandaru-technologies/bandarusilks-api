package com.bandarusilks.api.catalog.repository;

import com.bandarusilks.api.catalog.model.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    List<Product> findByFeaturedTrue();

    @Query("""
            SELECT p FROM Product p
            WHERE (:categorySlug IS NULL OR p.category.slug = :categorySlug)
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(p.fabric) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """)
    Page<Product> search(@Param("categorySlug") String categorySlug,
                          @Param("search") String search,
                          Pageable pageable);

    long countByStockQuantityLessThan(Integer qty);

    java.util.List<Product> findByStockQuantityLessThanOrderByStockQuantityAsc(Integer qty);
}
