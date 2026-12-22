package com.nulvora.nulvora.api.melhorEnvio.dto;

public record MelhorEnvioTokenRequest(
        String grant_type,
        String client_id,
        String client_secret,
        String redirect_uri,
        String code,
        String refresh_token
) {}