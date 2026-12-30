package com.nulvora.nulvora.admin.dashboard.dto.projection;

public interface TopSellingProductProjection {

    Long getProductId();

    String getProductName();

    Long getTotalSold();
}