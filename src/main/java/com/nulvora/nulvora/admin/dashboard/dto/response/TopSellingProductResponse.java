package com.nulvora.nulvora.admin.dashboard.dto.response;

public record TopSellingProductResponse(
        Long productId,
        String productName,
        Long totalSold
) {}