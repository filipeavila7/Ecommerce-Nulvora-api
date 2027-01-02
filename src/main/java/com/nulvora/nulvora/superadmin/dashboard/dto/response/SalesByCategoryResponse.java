package com.nulvora.nulvora.superadmin.dashboard.dto.response;

public record SalesByCategoryResponse(
        Long categoryId,
        String categoryName,
        Long totalSold
) {}