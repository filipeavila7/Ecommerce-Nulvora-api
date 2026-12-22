package com.nulvora.nulvora.api.melhorEnvio.config;

import com.nulvora.nulvora.api.melhorEnvio.client.MelhorEnvioClient;
import com.nulvora.nulvora.api.melhorEnvio.dto.*;
import com.nulvora.nulvora.api.melhorEnvio.service.MelhorEnvioAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShippingService {

    private final MelhorEnvioClient melhorEnvioClient;
    private final MelhorEnvioAuthService authService;
    private final MelhorEnvioProperties melhorEnvioProperties;
    private final ShippingPackageProperties packageProperties;

    public List<ShippingOptionResponse> calculateShipping(
            String destinationZipCode,
            BigDecimal insuranceValue
    ) {
        MelhorEnvioQuoteRequest request = new MelhorEnvioQuoteRequest(
                new MelhorEnvioAddressRequest(normalizeZipCode(
                        melhorEnvioProperties.originPostalCode()
                )),
                new MelhorEnvioAddressRequest(normalizeZipCode(destinationZipCode)),
                List.of(new MelhorEnvioVolumeRequest(
                        packageProperties.width(),
                        packageProperties.height(),
                        packageProperties.length(),
                        packageProperties.weight(),
                        insuranceValue
                )),
                new MelhorEnvioOptionsRequest(false, false)
        );

        return melhorEnvioClient.calculateShipping(
                        "Bearer " + authService.getValidAccessToken(),
                        melhorEnvioProperties.userAgent(),
                        request
                ).stream()
                .filter(option ->
                        option.customPrice() != null &&
                                option.customDeliveryTime() != null
                )
                .map(option -> new ShippingOptionResponse(
                        option.id(),
                        option.name(),
                        option.company().name(),
                        option.company().picture(),
                        option.customPrice(),
                        option.customDeliveryTime()
                ))
                .toList();
    }

    private String normalizeZipCode(String zipCode) {
        return zipCode.replaceAll("\\D", "");
    }
}