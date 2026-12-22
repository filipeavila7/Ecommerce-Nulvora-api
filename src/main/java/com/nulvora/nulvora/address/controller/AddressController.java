package com.nulvora.nulvora.address.controller;

import com.nulvora.nulvora.address.service.AddressService;
import com.nulvora.nulvora.api.viaCep.dto.ViaCepResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/address")
public class AddressController {
    private final AddressService addressService;

    @GetMapping("/zipcode/{zipCode}")
    public ResponseEntity<ViaCepResponse> findAddressByZipCode(
            @PathVariable String zipCode
    ) {
        return ResponseEntity.ok(
                addressService.findAddressByZipCode(zipCode)
        );
    }
}
