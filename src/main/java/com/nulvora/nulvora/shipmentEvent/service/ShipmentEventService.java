package com.nulvora.nulvora.shipmentEvent.service;

import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.repository.OrderRepository;
import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import com.nulvora.nulvora.shipment.repository.ShipmentRepository;
import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;
import com.nulvora.nulvora.shipmentEvent.entity.ShipmentEvent;
import com.nulvora.nulvora.shipmentEvent.mapper.ShipmentEventMapper;
import com.nulvora.nulvora.shipmentEvent.repository.ShipmentEventRepository;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentEventService {
    private final ShipmentEventRepository shipmentEventRepository;
    private final GlobalHelperService globalHelperService;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventMapper shipmentEventMapper;
    private final OrderRepository orderRepository;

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

    // get de todos os eventos de um envio
    public List<ShipmentEventResponse> getShipmentEvents(UUID orderId) {

        User user = globalHelperService.getLoggedUser();

        Order order = orderRepository.findByUserIdAndOrderId(user.getId(), orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "pedido não encontrado."
                ));

        Shipment shipmentOrder = shipmentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Envio não encontrado."
                ));

        // pega o envio do usuario logado
        Shipment shipment = shipmentRepository
                .findByIdAndOrderUserId(shipmentOrder.getId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Envio não encontrado."
                ));

        return shipmentEventRepository
                .findAllByShipmentIdOrderByOccurredAtAsc(shipment.getId())
                .stream()
                .map(shipmentEventMapper::toResponse)
                .toList();
    }


    public ShipmentEventResponse getLatestShipmentEvent(Long shipmentId) {

        User user = globalHelperService.getLoggedUser();

        Shipment shipment = shipmentRepository
                .findByIdAndOrderUserId(shipmentId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Envio não encontrado."
                ));

        return shipmentEventRepository
                .findFirstByShipmentIdOrderByOccurredAtDesc(shipment.getId())
                .map(shipmentEventMapper::toResponse)
                .orElse(null);
    }
}
