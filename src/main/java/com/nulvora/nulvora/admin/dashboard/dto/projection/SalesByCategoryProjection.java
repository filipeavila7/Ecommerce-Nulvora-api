package com.nulvora.nulvora.admin.dashboard.dto.projection;

public interface SalesByCategoryProjection {

    Long getCategoryId();

    String getCategoryName();

    Long getTotalSold();
}