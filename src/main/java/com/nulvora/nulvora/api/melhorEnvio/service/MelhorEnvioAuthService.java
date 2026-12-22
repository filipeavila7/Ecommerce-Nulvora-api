package com.nulvora.nulvora.api.melhorEnvio.service;



import com.nulvora.nulvora.api.melhorEnvio.client.MelhorEnvioClient;
import com.nulvora.nulvora.api.melhorEnvio.config.MelhorEnvioProperties;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenRequest;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenResponse;
import com.nulvora.nulvora.api.melhorEnvio.entity.MelhorEnvioToken;
import com.nulvora.nulvora.api.melhorEnvio.repository.MelhorEnvioTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MelhorEnvioAuthService {

    private final MelhorEnvioProperties properties;
    private final MelhorEnvioClient melhorEnvioClient;
    private final MelhorEnvioTokenRepository tokenRepository;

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


    @Transactional
    public void exchangeCode(String code) {
        MelhorEnvioTokenRequest request = new MelhorEnvioTokenRequest(
                "authorization_code",
                properties.clientId(),
                properties.clientSecret(),
                properties.redirectUri(),
                code,
                null
        );

        MelhorEnvioTokenResponse response =
                melhorEnvioClient.getAccessToken(request);

        MelhorEnvioToken token = tokenRepository.findById(1L)
                .orElseGet(MelhorEnvioToken::new);

        token.setId(1L);
        token.setAccessToken(response.accessToken());
        token.setRefreshToken(response.refreshToken());
        token.setExpiresAt(Instant.now().plusSeconds(response.expiresIn()));

        tokenRepository.save(token);
    }

    public String getValidAccessToken() {
        MelhorEnvioToken token = tokenRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException(
                        "Integração com Melhor Envio não autorizada"
                ));

        // Renova se faltar menos de 5 minutos para expirar
        if (token.getExpiresAt().isBefore(Instant.now().plusSeconds(300))) {
            refreshToken();

            token = tokenRepository.findById(1L)
                    .orElseThrow(() -> new IllegalStateException(
                            "Token do Melhor Envio não encontrado"
                    ));
        }

        return token.getAccessToken();
    }


    @Transactional
    private void refreshToken() {
        MelhorEnvioToken token = tokenRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException(
                        "Token do Melhor Envio não encontrado"
                ));

        MelhorEnvioTokenRequest request = new MelhorEnvioTokenRequest(
                "refresh_token",
                properties.clientId(),
                properties.clientSecret(),
                properties.redirectUri(),
                null,
                token.getRefreshToken()
        );

        MelhorEnvioTokenResponse response =
                melhorEnvioClient.getAccessToken(request);

        token.setAccessToken(response.accessToken());
        token.setRefreshToken(response.refreshToken());
        token.setExpiresAt(Instant.now().plusSeconds(response.expiresIn()));

        tokenRepository.save(token);
    }
}
