package com.nulvora.nulvora.product.service;

import com.nulvora.nulvora.product.dto.response.VariantPricing;
import com.nulvora.nulvora.promotions.entity.Promotion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProductPricingService {

    public VariantPricing calculate(
            BigDecimal originalPrice,
            Promotion promotion
    ) {
        if (promotion == null) {
            return new VariantPricing(originalPrice, null);
        }

        BigDecimal discount = originalPrice
                .multiply(promotion.getDiscountValue())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal finalPrice = originalPrice.subtract(discount);

        return new VariantPricing(finalPrice, promotion.getDiscountValue());
    }
}