package com.nulvora.nulvora.superadmin.dashboard.dto.response;

public record TopSellingProductResponse(
        Long productId,
        String productName,
        Long totalSold
) {}