package com.nulvora.nulvora.order.repository;

import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {



    Page<Order> findAllByUserId(Long userId, Pageable pageable);

    Optional<Order> findByUserIdAndOrderId(Long userId, UUID orderId);

    Page<Order> findAllByUserIdAndStatus(
            Long userId,
            OrderStatus status,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT o
    FROM Order o
    WHERE o.id = :id
""")
    Optional<Order> findByIdWithLock(@Param("id") Long id);

    @Query("""
    SELECT o.id
    FROM Order o
    WHERE o.status = :status
    AND o.stockReservationExpiresAt <= :now
""")
    List<Long> findExpiredPendingOrderIds(
            @Param("status") OrderStatus status,
            @Param("now") LocalDateTime now
    );
}
