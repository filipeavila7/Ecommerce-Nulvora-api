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

    // Pegar produtos com promoções ativas, ordenados pela criação da promoção
    @Query("""
    SELECT pp.product
    FROM PromotionProduct pp
    JOIN pp.promotion p
    WHERE p.active = true
      AND p.startAt <= :now
      AND p.expireAt >= :now
      AND pp.product.active = true
    ORDER BY p.createdAt DESC
""")
    Page<Product> findPromotionalProducts(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );


    @Query("""
    SELECT pp.product.id, p.discountValue
    FROM PromotionProduct pp
    JOIN pp.promotion p
    WHERE pp.product.id IN :productIds
      AND p.active = true
      AND p.startAt <= :now
      AND p.expireAt >= :now
""")
    List<Object[]> findActiveDiscountsByProductIds(
            @Param("productIds") List<Long> productIds,
            @Param("now") LocalDateTime now
    );
}
