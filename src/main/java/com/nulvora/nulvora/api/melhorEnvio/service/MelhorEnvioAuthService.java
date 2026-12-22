package com.nulvora.nulvora.api.melhorEnvio.service;



import com.nulvora.nulvora.api.melhorEnvio.config.MelhorEnvioProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class MelhorEnvioAuthService {

    private final MelhorEnvioProperties properties;

    public String getAuthorizationUrl() {
        return UriComponentsBuilder
                .fromUriString(properties.baseUrl())
                .path("/oauth/authorize")
                .queryParam("client_id", properties.clientId())
                .queryParam("redirect_uri", properties.redirectUri())
                .queryParam("response_type", "code")
                .queryParam("scope", "shipping-calculate")
                .queryParam("state", "nulvora")
                .build()
                .encode()
                .toUriString();
    }
}
