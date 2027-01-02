package com.nulvora.nulvora.superadmin.dashboard.repository;

import com.nulvora.nulvora.superadmin.dashboard.dto.projection.SalesByCategoryProjection;
import com.nulvora.nulvora.superadmin.dashboard.dto.projection.TopSellingProductProjection;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


public interface DashboardRepository extends Repository<Order, Long> {
    // Faturamento total do período
    @Query("""
        SELECT COALESCE(SUM(o.total), 0)
        FROM Order o
        WHERE o.status = :status
        AND o.paidAt >= :startDate
        AND o.paidAt < :endDate
    """)
    BigDecimal findTotalRevenue(
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Quantidade total de unidades vendidas no período
    @Query("""
        SELECT COALESCE(SUM(oi.quantity), 0)
        FROM OrderItem oi
        WHERE oi.order.status = :status
        AND oi.order.paidAt >= :startDate
        AND oi.order.paidAt < :endDate
    """)
    Long findTotalProductsSold(
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Produtos mais vendidos no período
    @Query("""
        SELECT
            p.id AS productId,
            p.name AS productName,
            SUM(oi.quantity) AS totalSold
        FROM OrderItem oi
        JOIN oi.productVariant pv
        JOIN pv.product p
        WHERE oi.order.status = :status
        AND oi.order.paidAt >= :startDate
        AND oi.order.paidAt < :endDate
        GROUP BY p.id, p.name
        ORDER BY SUM(oi.quantity) DESC
    """)
    List<TopSellingProductProjection> findTopSellingProducts(
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    // Vendas agrupadas por categoria
    @Query("""
        SELECT
            c.id AS categoryId,
            c.name AS categoryName,
            SUM(oi.quantity) AS totalSold
        FROM OrderItem oi
        JOIN oi.productVariant pv
        JOIN pv.product p
        JOIN p.category c
        WHERE oi.order.status = :status
        AND oi.order.paidAt >= :startDate
        AND oi.order.paidAt < :endDate
        GROUP BY c.id, c.name
        ORDER BY SUM(oi.quantity) DESC
    """)
    List<SalesByCategoryProjection> findSalesByCategory(
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}

