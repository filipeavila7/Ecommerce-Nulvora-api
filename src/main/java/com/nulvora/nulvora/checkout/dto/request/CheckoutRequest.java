package com.nulvora.nulvora.checkout.dto.request;

import java.util.List;

public record CheckoutRequest(
        List<CheckoutItemRequest> items,
        String couponCode
) {}