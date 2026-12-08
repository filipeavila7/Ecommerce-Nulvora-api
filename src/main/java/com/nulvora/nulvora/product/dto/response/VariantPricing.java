package com.nulvora.nulvora.product.dto.response;

import java.math.BigDecimal;

public record VariantPricing(
        BigDecimal finalPrice,
        BigDecimal discountPercentage
) {}