package com.nulvora.nulvora.order.dto.response;

public record OrderAddressResponse(
        Long id,
        String zipCode,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state
) {
}
