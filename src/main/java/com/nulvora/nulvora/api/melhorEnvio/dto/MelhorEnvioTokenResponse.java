package com.nulvora.nulvora.api.melhorEnvio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MelhorEnvioTokenResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        Long expiresIn,

        @JsonProperty("refresh_token")
        String refreshToken,

        String scope
) {}