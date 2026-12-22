package com.nulvora.nulvora.api.melhorEnvio.client;


import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioQuoteRequest;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioQuoteResponse;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenRequest;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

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


    @PostMapping(
            value = "/api/v2/me/shipment/calculate",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    List<MelhorEnvioQuoteResponse> calculateShipping(
            @RequestHeader("Authorization") String authorization,
            @RequestHeader("User-Agent") String userAgent,
            @RequestBody MelhorEnvioQuoteRequest request
    );
}
