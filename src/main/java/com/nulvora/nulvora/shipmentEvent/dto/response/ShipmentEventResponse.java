package com.nulvora.nulvora.shipmentEvent.dto.response;

import com.nulvora.nulvora.shipment.entity.ShipmentStatus;

import java.time.Instant;

public record ShipmentEventResponse(
        Long id,
        ShipmentStatus status,
        String description,
        String location,
        Instant occurredAt
) {
}
