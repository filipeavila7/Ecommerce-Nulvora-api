package com.nulvora.nulvora.shipment.dto.response;

import com.nulvora.nulvora.order.dto.response.OrderResponse;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;

import java.time.Instant;

public record ShipmentResponse(
        Long id,
        ShipmentStatus status,
        String trackingCode,
        String carrier,
        Instant shippedAt,
        Instant estimatedDeliveryAt,
        Instant deliveredAt,
        OrderResponse order
) {
}
