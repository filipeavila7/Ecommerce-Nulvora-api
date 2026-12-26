package com.nulvora.nulvora.product.repository;

import com.nulvora.nulvora.product.dto.response.ProductSumaryResponse;
import com.nulvora.nulvora.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    Optional<Product> findByIdAndActiveTrue(Long productId);

    Page<Product> findAllByActiveTrue(Pageable pageable);

    Page<Product> findByActiveTrueAndCreatedAtAfter(
            LocalDateTime date,
            Pageable pageable
    );

    List<Product> findAllByCategoryId(Long categoryId);

    Page<Product> findAllByCategoryId(Long categoryId, Pageable pageable);

    // retorna todos os produtos ativos ja montando o dto e com seus respectivos preços minimos dentre as variantes
    @Query("""
    SELECT new com.nulvora.nulvora.product.dto.response.ProductSumaryResponse(
        p.id,
        p.name,
        p.imageUrl,
        MIN(v.price),
        null,
        null
    )
    FROM Product p
    LEFT JOIN p.productVariants v ON v.active = true
    WHERE p.active = true
    GROUP BY p.id, p.name, p.imageUrl
""")
    Page<ProductSumaryResponse> findAllSummaries(Pageable pageable);



    @Query("""
    SELECT p.id, MIN(v.price)
    FROM Product p
    LEFT JOIN p.productVariants v ON v.active = true
    WHERE p.id IN :productIds
    GROUP BY p.id   
""")
    List<Object[]> findMinPricesByProductIds(
            @Param("productIds") List<Long> productIds
    );



}
