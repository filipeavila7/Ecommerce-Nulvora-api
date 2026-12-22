package com.nulvora.nulvora.api.melhorEnvio.dto;

public record MelhorEnvioOptionsRequest(
        Boolean receipt,
        Boolean own_hand
) {}