package com.nulvora.nulvora.api.melhorEnvio.config;

import com.nulvora.nulvora.address.entity.Address;
import com.nulvora.nulvora.address.mapper.AddressMapper;
import com.nulvora.nulvora.address.repository.AddressRepository;
import com.nulvora.nulvora.api.melhorEnvio.client.MelhorEnvioClient;
import com.nulvora.nulvora.api.melhorEnvio.dto.*;
import com.nulvora.nulvora.api.melhorEnvio.service.MelhorEnvioAuthService;
import com.nulvora.nulvora.checkout.dto.response.CheckoutShippingResponse;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShippingService {

    private final MelhorEnvioClient melhorEnvioClient;
    private final MelhorEnvioAuthService authService;
    private final MelhorEnvioProperties melhorEnvioProperties;
    private final ShippingPackageProperties packageProperties;
    private final AddressRepository addressRepository;
    private final GlobalHelperService globalHelperService;
    private final AddressMapper addressMapper;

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

    public CheckoutShippingResponse calculateShipping(BigDecimal insuranceValue) {
        User user = globalHelperService.getLoggedUser();

        Address address = addressRepository
                .findByUserIdAndDefaultAddressTrue(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cadastre um endereço antes de calcular o frete"
                ));

        ShippingOptionResponse shipping = calculateShipping(
                address.getZipCode(),
                insuranceValue
        ).stream()
                .min(Comparator.comparing(ShippingOptionResponse::price))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nenhuma opção de frete disponível"
                ));

        return new CheckoutShippingResponse(
                addressMapper.toAddressResponse(address),
                shipping
        );
    }

    private String normalizeZipCode(String zipCode) {
        return zipCode.replaceAll("\\D", "");
    }
}