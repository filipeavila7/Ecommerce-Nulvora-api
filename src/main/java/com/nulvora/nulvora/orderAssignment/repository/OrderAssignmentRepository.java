package com.nulvora.nulvora.orderAssignment.repository;

import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderAssignment.entity.OrderAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;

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
}
