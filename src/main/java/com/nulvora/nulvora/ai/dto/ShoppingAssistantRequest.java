package com.nulvora.nulvora.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record ShoppingAssistantRequest(
        @NotBlank(message = "A mensagem é obrigatória")
        String message
) {}
