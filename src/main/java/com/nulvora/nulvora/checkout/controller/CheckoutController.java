package com.nulvora.nulvora.checkout.controller;


import com.nulvora.nulvora.checkout.dto.request.CheckoutRequest;
import com.nulvora.nulvora.checkout.dto.response.CheckoutResponse;
import com.nulvora.nulvora.checkout.service.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/preview")
    public ResponseEntity<CheckoutResponse> preview(
            @RequestBody CheckoutRequest request
    ) {
        return ResponseEntity.ok(checkoutService.preview(request));
    }
}