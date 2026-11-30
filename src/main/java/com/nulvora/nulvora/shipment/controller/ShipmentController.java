package com.nulvora.nulvora.shipment.controller;

import com.nulvora.nulvora.shipment.dto.response.ShipmentResponse;
import com.nulvora.nulvora.shipment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/shipment")
public class ShipmentController {
    private final ShipmentService shipmentService;

    @GetMapping("/my-shipments")
    public ResponseEntity<Page<ShipmentResponse>> getMyShipments(
            @RequestParam Boolean delivered,
            @PageableDefault(
                    size = 12,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                shipmentService.getMyShipments(delivered, pageable)
        );
    }
}
