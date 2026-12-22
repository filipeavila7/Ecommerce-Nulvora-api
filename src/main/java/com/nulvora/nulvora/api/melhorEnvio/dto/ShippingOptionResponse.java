package com.nulvora.nulvora.api.melhorEnvio.dto;

import java.math.BigDecimal;

public record ShippingOptionResponse(
        Integer id,
        String name,
        String company,
        String companyPicture,
        BigDecimal price,
        Integer deliveryTime
) {}