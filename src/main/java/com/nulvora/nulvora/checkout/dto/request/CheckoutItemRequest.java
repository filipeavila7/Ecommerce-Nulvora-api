package com.nulvora.nulvora.checkout.dto.request;

public record CheckoutItemRequest(
        Long productVariantId,
        Integer quantity
) {}