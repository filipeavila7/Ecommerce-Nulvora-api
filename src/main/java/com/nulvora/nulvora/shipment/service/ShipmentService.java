package com.nulvora.nulvora.shipment.service;

import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import com.nulvora.nulvora.shipment.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    // gera o envio do usuario (status = preparing, antes do admin enviar o pedido de fato)
    @Transactional
    public void createShipment(Order order) {

        Shipment shipment = new Shipment();

        shipment.setOrder(order);
        shipment.setStatus(ShipmentStatus.PREPARING);
        shipment.setTrackingCode(generateTrackingCode());

        shipmentRepository.save(shipment);
    }


    private String generateTrackingCode() {
        return "NV-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
