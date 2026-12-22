package com.nulvora.nulvora.api.melhorEnvio.dto;

import java.math.BigDecimal;

public record MelhorEnvioVolumeRequest(
        Integer width,
        Integer height,
        Integer length,
        BigDecimal weight,
        BigDecimal insurance
) {
}
