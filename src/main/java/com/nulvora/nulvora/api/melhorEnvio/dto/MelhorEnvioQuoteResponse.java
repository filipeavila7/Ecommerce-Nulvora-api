package com.nulvora.nulvora.api.melhorEnvio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record MelhorEnvioQuoteResponse(
        Integer id,
        String name,

        @JsonProperty("custom_price")
        BigDecimal customPrice,

        @JsonProperty("custom_delivery_time")
        Integer customDeliveryTime,

        MelhorEnvioCompanyResponse company
) {
}
