package com.nulvora.nulvora.orderAssignment.repository;

import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderAssignment.entity.OrderAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.Optional;

public interface OrderAssignmentRepository extends JpaRepository<OrderAssignment, Long> {

    @Query("""
    SELECT COUNT(oa)
    FROM OrderAssignment oa
    JOIN oa.order o
    WHERE oa.admin.id = :adminId
    AND oa.unassignedAt IS NULL
    AND o.status IN :statuses
""")
    long countPendingOrdersByAdmin(
            Long adminId,
            Collection<OrderStatus> statuses
    );


    Page<OrderAssignment> findAllByAdminIdAndUnassignedAtIsNull(
            Long adminId,
            Pageable pageable
    );

    boolean existsByOrderIdAndAdminIdAndUnassignedAtIsNull(
            Long orderId,
            Long adminId
    );

    Optional<OrderAssignment> findByOrderIdAndAdminIdAndUnassignedAtIsNull(
            Long orderId,
            Long adminId
    );
}
