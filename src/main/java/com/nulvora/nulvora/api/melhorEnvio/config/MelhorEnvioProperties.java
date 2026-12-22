package com.nulvora.nulvora.api.melhorEnvio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "melhorenvio")
public record MelhorEnvioProperties(
        String clientId,
        String clientSecret,
        String redirectUri,
        String baseUrl,
        String userAgent,
        String originPostalCode
) {
}
