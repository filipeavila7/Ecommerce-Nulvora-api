package com.nulvora.nulvora.address.dto.response;



public record AddressResponse(
        Long id,
        String street,
        String number,
        String neighborhood,
        String city,
        String state,
        String zipCode,
        String complement,
        boolean defaultAddress
) {
}
