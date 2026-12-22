package com.nulvora.nulvora.api.melhorEnvio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "shipping.package")
public record ShippingPackageProperties(
        Integer width,
        Integer height,
        Integer length,
        BigDecimal weight
) {}