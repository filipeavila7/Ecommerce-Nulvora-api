package com.nulvora.nulvora.promotionProduct.repository;

import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.promotionProduct.entity.PromotionProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PromotionProductRepository extends JpaRepository<PromotionProduct, Long> {

    Optional<PromotionProduct> findByProduct(Product product);

    void deleteAllByProductCategoryId(Long categoryId);

    Page<PromotionProduct> findAllByPromotionId(
            Long promotionId,
            Pageable pageable
    );

    void deleteAllByProductCategoryIdAndPromotionId(
            Long categoryId,
            Long promotionId
    );

    boolean existsByProductId(Long productId);

    // pegar produtos com promoções ativas ordenadas pela criação da associação entre produto e promoção
    @Query("""
        SELECT pp.product
        FROM PromotionProduct pp
        JOIN pp.promotion p
        JOIN pp.product product
        WHERE p.active = true
        AND p.startAt <= :now
        AND p.expireAt >= :now
        AND product.active = true
        ORDER BY p.createdAt DESC
    """)
    List<Product> findPromotionalProducts(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );
}
