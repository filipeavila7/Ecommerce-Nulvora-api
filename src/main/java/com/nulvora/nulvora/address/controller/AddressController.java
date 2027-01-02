package com.nulvora.nulvora.address.controller;

import com.nulvora.nulvora.address.dto.request.AddressRequest;
import com.nulvora.nulvora.address.dto.request.PutAddressRequest;
import com.nulvora.nulvora.address.dto.response.AddressResponse;
import com.nulvora.nulvora.address.service.AddressService;
import com.nulvora.nulvora.api.viaCep.dto.ViaCepResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    // Editar endereço pelo ID
    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long addressId,
            @RequestBody @Valid PutAddressRequest request
    ) {
        return ResponseEntity.ok(
                addressService.updateAddress(request, addressId)
        );
    }

    // Buscar endereço específico do usuário logado
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getMyAddressById(
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
                addressService.getMyAddressById(addressId)
        );
    }

    // Buscar endereços do usuário logado (paginado)
    @GetMapping
    public ResponseEntity<Page<AddressResponse>> getMyAddress(
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                addressService.getMyAddress(pageable)
        );
    }


}
