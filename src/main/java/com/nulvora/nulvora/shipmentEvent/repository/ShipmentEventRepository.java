package com.nulvora.nulvora.shipmentEvent.repository;

import com.nulvora.nulvora.shipmentEvent.entity.ShipmentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentEventRepository extends JpaRepository<ShipmentEvent, Long> {

    List<ShipmentEvent> findAllByShipmentIdOrderByOccurredAtAsc(
            Long shipmentId
    );


    Optional<ShipmentEvent> findFirstByShipmentIdOrderByOccurredAtDesc(Long shipmentId);
}
