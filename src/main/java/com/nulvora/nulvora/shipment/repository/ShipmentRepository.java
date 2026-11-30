package com.nulvora.nulvora.shipment.repository;

import com.nulvora.nulvora.shipment.entity.Shipment;
import com.nulvora.nulvora.shipment.entity.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByOrderId(Long oderId);

    List<Shipment> findAllByNextEventAtLessThanEqualAndStatusIn(
            Instant now,
            Collection<ShipmentStatus> statuses
    );

    Page<Shipment> findAllByOrderUserIdAndStatusIn(
            Long userId,
            Collection<ShipmentStatus> statuses,
            Pageable pageable
    );

    Optional<Shipment> findByIdAndOrderUserId(Long id, Long userId);
}
