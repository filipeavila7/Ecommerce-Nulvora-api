package com.nulvora.nulvora.checkout.dto.response;

import com.nulvora.nulvora.address.dto.response.AddressResponse;
import com.nulvora.nulvora.api.melhorEnvio.dto.ShippingOptionResponse;

public record CheckoutShippingResponse(
        AddressResponse address,
        ShippingOptionResponse shipping
) {}