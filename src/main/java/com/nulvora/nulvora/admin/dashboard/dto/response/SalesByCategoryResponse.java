package com.nulvora.nulvora.admin.dashboard.dto.response;

public record SalesByCategoryResponse(
        Long categoryId,
        String categoryName,
        Long totalSold
) {}