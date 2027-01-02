package com.nulvora.nulvora.cartItens.dto.request;

import jakarta.validation.constraints.NotNull;

public record CartItemSelectionRequest(
        @NotNull Boolean selected
) {}