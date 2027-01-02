package com.nulvora.nulvora.superadmin.dashboard.dto.projection;

public interface TopSellingProductProjection {

    Long getProductId();

    String getProductName();

    Long getTotalSold();
}