package com.nulvora.nulvora.shipmentEvent.entity;

import com.nulvora.nulvora.common.entity.BaseEntity;
import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentEvent extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    @Column(nullable = false)
    private String description;

    private String location;

    private Instant occurredAt;
}
