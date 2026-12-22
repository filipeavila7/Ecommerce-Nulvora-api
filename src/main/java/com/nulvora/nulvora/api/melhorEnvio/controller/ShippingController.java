package com.nulvora.nulvora.api.melhorEnvio.controller;

import com.nulvora.nulvora.api.melhorEnvio.config.ShippingService;
import com.nulvora.nulvora.api.melhorEnvio.dto.MelhorEnvioQuoteResponse;
import com.nulvora.nulvora.api.melhorEnvio.dto.ShippingOptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;

    @GetMapping("/calculate")
    public ResponseEntity<List<ShippingOptionResponse>> calculateShipping(
            @RequestParam String zipCode,
            @RequestParam BigDecimal insuranceValue
    ) {
        return ResponseEntity.ok(
                shippingService.calculateShipping(zipCode, insuranceValue)
        );
    }
}