package com.nulvora.nulvora.api.melhorEnvio.controller;


import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenResponse;
import com.nulvora.nulvora.api.melhorEnvio.service.MelhorEnvioAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipping/oauth")
@RequiredArgsConstructor
public class MelhorEnvioAuthController {

    private final MelhorEnvioAuthService authService;

    @GetMapping("/authorize")
    public ResponseEntity<Void> authorize() {
        return ResponseEntity
                .status(302)
                .header(
                        HttpHeaders.LOCATION,
                        authService.getAuthorizationUrl()
                )
                .build();
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam String code) {
        authService.exchangeCode(code);

        return ResponseEntity.ok("Integração com Melhor Envio autorizada com sucesso!");
    }
}
