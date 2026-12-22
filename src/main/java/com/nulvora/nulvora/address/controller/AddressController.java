package com.nulvora.nulvora.address.controller;

import com.nulvora.nulvora.address.dto.request.AddressRequest;
import com.nulvora.nulvora.address.dto.response.AddressResponse;
import com.nulvora.nulvora.address.service.AddressService;
import com.nulvora.nulvora.api.viaCep.dto.ViaCepResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse createAddress(
            @Valid @RequestBody AddressRequest request
    ) {
        return addressService.createAdress(request);
    }


}
