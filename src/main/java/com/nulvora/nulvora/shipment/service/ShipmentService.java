package com.nulvora.nulvora.shipment.service;

import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.shipment.dto.response.ShipmentResponse;
import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import com.nulvora.nulvora.shipment.mapper.ShipmentMapper;
import com.nulvora.nulvora.shipment.repository.ShipmentRepository;
import com.nulvora.nulvora.shipmentEvent.service.ShipmentEventService;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService { // TODO - faltando testar

    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventService shipmentEventService;
    private final GlobalHelperService globalHelperService;
    private final ShipmentMapper shipmentMapper;


    // get todos os envios do usuario
    public Page<ShipmentResponse> getMyShipments(
            Boolean delivered,
            Pageable pageable
    ) {
        User user = globalHelperService.getLoggedUser();

        List<ShipmentStatus> statuses = delivered
                ? List.of(ShipmentStatus.DELIVERED)
                : List.of(
                ShipmentStatus.PREPARING,
                ShipmentStatus.IN_TRANSIT,
                ShipmentStatus.AT_DISTRIBUTION_CENTER,
                ShipmentStatus.OUT_FOR_DELIVERY
        );

        Page<Shipment> shipments =
                shipmentRepository.findAllByOrderUserIdAndStatusIn(
                        user.getId(),
                        statuses,
                        pageable
                );

        return shipments.map(shipmentMapper::toResponse);
    }


    // gera o envio do usuario (status = preparing, antes do admin enviar o pedido de fato)
    @Transactional
    public void createShipment(Order order) {

        Shipment shipment = new Shipment();

        shipment.setOrder(order);
        order.setStatus(OrderStatus.PROCESSING);
        shipment.setStatus(ShipmentStatus.PREPARING);
        shipment.setTrackingCode(generateTrackingCode());

        shipmentRepository.save(shipment);
    }

    // inciar a simulação do envio
    @Transactional
    public void startShipment(Order order) {

        // pega o envio
        Shipment shipment = shipmentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Envio não encontrado."
                ));

        Instant now = Instant.now();

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);
        shipment.setShippedAt(now);
        shipment.setEstimatedDeliveryAt(now.plus(3, ChronoUnit.DAYS));
        shipment.setNextEventAt(now.plus(1, ChronoUnit.MINUTES));

        // cria o primeiro evento
        shipmentEventService.createEvent(
                shipment,
                ShipmentStatus.IN_TRANSIT,
                "Centro de distribuição de origem",
                "Pedido despachado e encaminhado para transporte."
        );
    }

    // a cada x segundos, roda esse metodo
    @Scheduled(fixedRate = 30_000)
    @Transactional
    public void processShipments() {

        // pega todos os envios que tem esses status e que ja estão na hora de avançar para a proxima etapa
        List<Shipment> shipments =
                shipmentRepository.findAllByNextEventAtLessThanEqualAndStatusIn(
                        Instant.now(),
                        List.of(
                                ShipmentStatus.IN_TRANSIT,
                                ShipmentStatus.AT_DISTRIBUTION_CENTER,
                                ShipmentStatus.OUT_FOR_DELIVERY
                        )
                );

        // percorre eles e usa o metodo de avançar envio
        for (Shipment shipment : shipments) {
            advanceShipment(shipment);
        }
    }


    // avançar envio
    private void advanceShipment(Shipment shipment) {

        Instant now = Instant.now();

        switch (shipment.getStatus()) {

            // caso esteja em transito
            case IN_TRANSIT -> {
                // adiciona status futuro
                shipment.setStatus(ShipmentStatus.AT_DISTRIBUTION_CENTER);

                // adiciona proximo horario de evento
                shipment.setNextEventAt(now.plus(5, ChronoUnit.MINUTES));

                // cria o evento
                shipmentEventService.createEvent(
                        shipment,
                        ShipmentStatus.AT_DISTRIBUTION_CENTER,
                        "Centro de distribuição regional",
                        "Pedido chegou ao centro de distribuição."

                );
            }

            // caso tenha chegado no centro de distribuição
            case AT_DISTRIBUTION_CENTER -> {
                shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
                shipment.setNextEventAt(now.plus(3, ChronoUnit.MINUTES));

                shipmentEventService.createEvent(
                        shipment,
                        ShipmentStatus.OUT_FOR_DELIVERY,
                        "Unidade de distribuição local",
                        "Pedido saiu para entrega."

                );
            }

            // caso tenha saído para entrega
            case OUT_FOR_DELIVERY -> {

                // marca o status do envio como entregue
                shipment.setStatus(ShipmentStatus.DELIVERED);
                shipment.setDeliveredAt(now);
                shipment.setNextEventAt(null);

                // marca o pedido como entregue
                shipment.getOrder().setStatus(OrderStatus.DELIVERED);

                // cria o ultimo evento de entrega
                shipmentEventService.createEvent(
                        shipment,
                        ShipmentStatus.DELIVERED,
                        "Endereço de entrega",
                        "Pedido entregue ao destinatário."

                );
            }
        }
    }

    // gerar codigo de envio fictício
    private String generateTrackingCode() {
        return "NV-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
