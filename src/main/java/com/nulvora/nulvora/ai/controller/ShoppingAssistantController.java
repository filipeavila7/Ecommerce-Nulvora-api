package com.nulvora.nulvora.ai.controller;

import com.nulvora.nulvora.ai.dto.ShoppingAssistantRequest;
import com.nulvora.nulvora.ai.dto.ShoppingAssistantResponse;
import com.nulvora.nulvora.ai.service.ShoppingAssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class ShoppingAssistantController {

    private final ShoppingAssistantService assistantService;

    @PostMapping("/chat")
    public ResponseEntity<ShoppingAssistantResponse> chat(
            @Valid @RequestBody ShoppingAssistantRequest request
    ) {
        String response = assistantService.chat(request.message());

        return ResponseEntity.ok(
                new ShoppingAssistantResponse(response)
        );
    }
}