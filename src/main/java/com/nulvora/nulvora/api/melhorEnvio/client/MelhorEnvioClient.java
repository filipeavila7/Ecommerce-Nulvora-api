package com.nulvora.nulvora.api.melhorEnvio.client;


import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenRequest;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "melhorEnvioClient",
        url = "${melhorenvio.base-url}"
)
public interface MelhorEnvioClient {

    @PostMapping(
            value = "/oauth/token",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    MelhorEnvioTokenResponse getAccessToken(
            @RequestBody MelhorEnvioTokenRequest request
    );
}
