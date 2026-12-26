package com.nulvora.nulvora.order.dto.response;

import com.nulvora.nulvora.coupon.dto.response.CouponResponse;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderItens.dto.response.OrderItemResponse;
import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDetailsResponse(
        Long id,
        OrderStatus status,
        UUID orderId,

        BigDecimal originalSubtotal,
        BigDecimal promotionDiscount,
        BigDecimal couponDiscount,

        BigDecimal subtotal,
        BigDecimal shippingCost,
        BigDecimal total,

        LocalDateTime createdAt,
        List<OrderItemResponse> orderItems,
        CouponResponse coupon,

        OrderAddressResponse address,
        OrderShippingResponse shipping,
        LocalDateTime stockReservationExpiresAt,

        String checkoutUrl,

        ShipmentEventResponse shipmentEvent



) {
}