package com.nulvora.nulvora.checkout.dto.response;

import java.math.BigDecimal;

public record CheckoutItemResponse(
        Long productVariantId,
        Integer quantity,

        BigDecimal originalPrice,
        BigDecimal finalPrice,

        BigDecimal originalSubtotal,
        BigDecimal subtotal,
        BigDecimal totalDiscount
) {}