package com.nulvora.nulvora.cartItens.repository;

import com.nulvora.nulvora.cartItens.entity.CartItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartIdAndProductVariantId(Long cartId, Long productVariantId);

    Optional<CartItem> findByIdAndCartId(Long cartItemId, Long cartId);

    List<CartItem> findByCartId(Long cartId);

    Page<CartItem> findByCartId(Long cartId, Pageable pageable);

    @Query("""
    SELECT COALESCE(SUM(ci.quantity), 0)
    FROM CartItem ci
    WHERE ci.cart.id = :cartId
""")
    Integer countTotalItemsByCartId(Long cartId);


    @Modifying
    @Query("""
    UPDATE CartItem ci
    SET ci.selected = :selected
    WHERE ci.cart.id = :cartId
""")
    void updateSelectionByCartId(Long cartId, boolean selected);
}
