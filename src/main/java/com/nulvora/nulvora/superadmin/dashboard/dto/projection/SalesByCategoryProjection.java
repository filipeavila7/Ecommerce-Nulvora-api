package com.nulvora.nulvora.superadmin.dashboard.dto.projection;

public interface SalesByCategoryProjection {

    Long getCategoryId();

    String getCategoryName();

    Long getTotalSold();
}