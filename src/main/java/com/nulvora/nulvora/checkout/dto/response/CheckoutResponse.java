package com.nulvora.nulvora.checkout.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutResponse(
        List<CheckoutItemResponse> items,

        BigDecimal originalSubtotal,
        BigDecimal promotionDiscount,
        BigDecimal subtotal,

        BigDecimal couponDiscount,
        BigDecimal shippingCost,
        BigDecimal total,
        CheckoutShippingResponse checkoutShippingResponse
) {}