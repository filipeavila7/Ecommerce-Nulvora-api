package com.nulvora.nulvora.superadmin.dashboard.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal totalRevenue,
        Long totalProductsSold,
        List<TopSellingProductResponse> topSellingProducts,
        List<SalesByCategoryResponse> salesByCategory
) {}