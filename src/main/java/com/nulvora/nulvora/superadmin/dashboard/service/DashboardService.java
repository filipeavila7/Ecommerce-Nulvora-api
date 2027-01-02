
package com.nulvora.nulvora.superadmin.dashboard.service;

import com.nulvora.nulvora.superadmin.dashboard.dto.response.*;
import com.nulvora.nulvora.superadmin.dashboard.repository.DashboardRepository;
import com.nulvora.nulvora.order.entity.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Integer year, Integer month) {

        OrderStatus paidStatus = OrderStatus.PAID;

        LocalDateTime startDate;
        LocalDateTime endDate;

        if (month != null) {
            YearMonth yearMonth = YearMonth.of(year, month);

            startDate = yearMonth.atDay(1).atStartOfDay();
            endDate = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        } else {
            startDate = LocalDate.of(year, 1, 1).atStartOfDay();
            endDate = LocalDate.of(year + 1, 1, 1).atStartOfDay();
        }

        var totalRevenue = dashboardRepository.findTotalRevenue(
                paidStatus, startDate, endDate
        );

        var totalProductsSold = dashboardRepository.findTotalProductsSold(
                paidStatus, startDate, endDate
        );

        var topSellingProducts = dashboardRepository.findTopSellingProducts(
                        paidStatus,
                        startDate,
                        endDate,
                        PageRequest.of(0, 5)
                ).stream()
                .map(product -> new TopSellingProductResponse(
                        product.getProductId(),
                        product.getProductName(),
                        product.getTotalSold()
                ))
                .toList();

        var salesByCategory = dashboardRepository.findSalesByCategory(
                        paidStatus, startDate, endDate
                ).stream()
                .map(category -> new SalesByCategoryResponse(
                        category.getCategoryId(),
                        category.getCategoryName(),
                        category.getTotalSold()
                ))
                .toList();

        return new DashboardResponse(
                totalRevenue,
                totalProductsSold,
                topSellingProducts,
                salesByCategory
        );
    }
}
