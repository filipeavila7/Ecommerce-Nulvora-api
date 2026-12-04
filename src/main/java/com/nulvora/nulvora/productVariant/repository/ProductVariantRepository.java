package com.nulvora.nulvora.productVariant.repository;

import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {


    // retorna o menor valor dentre os preçoes das variantes do produto
    @Query("""
    SELECT MIN(v.price)
    FROM ProductVariant v
    WHERE v.product.id = :productId
""")
    BigDecimal findMinPriceByProductId(Long productId);

    Page<ProductVariant> findAllByProductIdAndActiveTrue(Long productId, Pageable pageable);


    List<ProductVariant> findAllByIdInAndActiveTrue(Collection<Long> ids);

    boolean existsBySku(String sku);


    Optional<ProductVariant> findByIdAndActiveTrue(Long variantId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pv
    FROM ProductVariant pv
    WHERE pv.id = :id
    AND pv.active = true
""")
    Optional<ProductVariant> findByIdWithLock(@Param("id") Long id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT pv
    FROM ProductVariant pv
    WHERE pv.id = :id
""")
    Optional<ProductVariant> findByIdWithLockForUpdate(
            @Param("id") Long id
    );
}
