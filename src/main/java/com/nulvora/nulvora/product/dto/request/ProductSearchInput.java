package com.nulvora.nulvora.product.dto.request;

import java.math.BigDecimal;

public record ProductSearchInput(
        String query,
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer limit
) {}