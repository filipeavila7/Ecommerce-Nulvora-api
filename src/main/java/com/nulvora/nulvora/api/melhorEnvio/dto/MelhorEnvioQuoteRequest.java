package com.nulvora.nulvora.api.melhorEnvio.dto;

import java.util.List;

public record MelhorEnvioQuoteRequest(
        MelhorEnvioAddressRequest from,
        MelhorEnvioAddressRequest to,
        List<MelhorEnvioVolumeRequest> volumes,
        MelhorEnvioOptionsRequest options
) {
}
