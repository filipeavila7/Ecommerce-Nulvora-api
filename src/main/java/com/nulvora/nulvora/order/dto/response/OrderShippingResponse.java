package com.nulvora.nulvora.order.dto.response;

import java.math.BigDecimal;

public record OrderShippingResponse(
        Long id,
        String carrierName,
        String carrierLogo,
        String serviceName,
        BigDecimal shippingCost,
        Integer deliveryTime
) {
}
