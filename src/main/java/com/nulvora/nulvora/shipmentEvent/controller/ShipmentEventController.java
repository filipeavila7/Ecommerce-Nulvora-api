package com.nulvora.nulvora.shipmentEvent.controller;

import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;
import com.nulvora.nulvora.shipmentEvent.service.ShipmentEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shipment-event")
public class ShipmentEventController {
    private final ShipmentEventService shipmentEventService;

    @GetMapping("/{orderId}/events")
    public ResponseEntity<List<ShipmentEventResponse>> getShipmentEvents(
            @PathVariable("orderId") UUID orderId
    ) {
        return ResponseEntity.ok(
                shipmentEventService.getShipmentEvents(orderId)
        );
    }
}
