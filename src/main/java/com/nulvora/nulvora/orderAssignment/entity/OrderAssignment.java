package com.nulvora.nulvora.orderAssignment.entity;

import com.nulvora.nulvora.common.entity.BaseEntity;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class OrderAssignment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_id")
    private User assignedBy; // o usuario que atribuiu essa encomenda (null se for automático)

    private Instant assignedAt; // quando a encomenda foi atribuída

    private Instant unassignedAt; // quando ela foi enviada

    private Instant deadlineAt; // data limite para atribuir
}