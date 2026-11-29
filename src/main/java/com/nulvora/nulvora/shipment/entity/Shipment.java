package com.nulvora.nulvora.shipment.entity;

import com.nulvora.nulvora.common.entity.BaseEntity;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.shipmentEvent.entity.ShipmentEvent;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Shipment extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // status
    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    // código de rastreio simulado
    @Column(unique = true)
    private String trackingCode;

    // Nome da transportadora simulada
    private String carrier;

    // Quando o admin marcou como enviado
    private Instant shippedAt;

    // Previsão de entrega
    private Instant estimatedDeliveryAt;

    // Data efetiva da entrega
    private Instant deliveredAt;

    // Próximo evento da simulação
    private Instant nextEventAt;

    // eventos
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL)
    private List<ShipmentEvent> events = new ArrayList<>();



}
