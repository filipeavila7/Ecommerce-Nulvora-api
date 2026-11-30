package com.nulvora.nulvora.shipmentEvent.service;

import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import com.nulvora.nulvora.shipmentEvent.entity.ShipmentEvent;
import com.nulvora.nulvora.shipmentEvent.repository.ShipmentEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ShipmentEventService {
    private final ShipmentEventRepository shipmentEventRepository;

    // criar evento de envio
    public void createEvent(Shipment shipment, ShipmentStatus shipmentStatus, String location,
    String description){

        ShipmentEvent shipmentEvent = new ShipmentEvent();
        shipmentEvent.setDescription(description);
        shipmentEvent.setLocation(location);
        shipmentEvent.setStatus(shipmentStatus);
        shipmentEvent.setShipment(shipment);
        shipmentEvent.setOccurredAt(Instant.now());

        shipmentEventRepository.save(shipmentEvent);
    }
}
