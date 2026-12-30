package com.nulvora.nulvora.order.entity;

import com.nulvora.nulvora.common.entity.BaseEntity;
import com.nulvora.nulvora.coupon.entity.Coupon;
import com.nulvora.nulvora.orderItens.entity.OrderItem;
import com.nulvora.nulvora.payment.entity.Payment;
import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column
    private LocalDateTime stockReservationExpiresAt;

    @Column
    private LocalDateTime paidAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal originalSubtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal promotionDiscount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal couponDiscount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal shippingCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(nullable = false)
    private UUID orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // o CacadeType.ALL permite tambem que salve os orderItens automaticamente apos salvar a order
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order")
    private List<Payment> payments;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Shipment shipment;

    // snapShot do endereço do cliente
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_address_id")
    private OrderAddress address;


    // snapShot das informações da transportadora
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "shipping_id")
    private OrderShipping shipping;
}
