package com.nulvora.nulvora.productVariant.dto.response;

import com.nulvora.nulvora.productImg.dto.response.ProductImgResponse;

import java.math.BigDecimal;
import java.util.List;

public record ProductVariantDetailsResponse(
        Long id,
        String name,
        String sku,
        BigDecimal originalPrice,
        BigDecimal finalPrice,
        Integer discountPercentage,
        Integer stockQuantity,
        boolean isDefault,
        boolean active,
        List<ProductImgResponse> productImgs,
        List<ProductVariantAttributesResponse> attributes
) {
}