package com.nulvora.nulvora.order.controller;

import com.nulvora.nulvora.order.dto.request.OrderRequest;
import com.nulvora.nulvora.order.dto.response.OrderCheckoutResponse;
import com.nulvora.nulvora.order.dto.response.OrderResponse;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.order.service.OrderService;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // TODO - criar enpoint de detalhes de um pedido

    // criar pedido
    @PostMapping()
    public ResponseEntity<OrderCheckoutResponse> createOrder(
            @Valid @RequestBody OrderRequest request
    ) throws StripeException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.createOrder(request));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable
    ) {
        if (status == null) {
            return ResponseEntity.ok(orderService.getUserOrders(pageable));
        }

        return ResponseEntity.ok(
                orderService.getOrdersByStatus(status, pageable)
        );
    }

    // get de todos os pedidos do usuario
    @GetMapping("/my-orders")
    public ResponseEntity<Page<OrderResponse>> getUserOrders(
            @PageableDefault(
                    size = 12,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(orderService.getUserOrders(pageable));
    }


    @PatchMapping("/admin/{orderId}/ship")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> shipOrder(
            @PathVariable Long orderId
    ) {
        orderService.shipOrder(orderId);
        return ResponseEntity.noContent().build();
    }
}
