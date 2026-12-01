package com.nulvora.nulvora.orderAssignment.controller;

import com.nulvora.nulvora.orderAssignment.dto.response.OrderAssignedResponse;
import com.nulvora.nulvora.orderAssignment.service.OrderAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/order-assignments")
@RequiredArgsConstructor
public class OrderAssignmentController {

    private final OrderAssignmentService orderAssignmentService;

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderAssignedResponse>> getMyAssignedOrders(
            @PageableDefault(
                    size = 12,
                    sort = "assignedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                orderAssignmentService.getMyAssignedOrders(pageable)
        );
    }
}