package com.nulvora.nulvora.category.dto.response;

public record CategoryResponse(
        Long id,
        String name,
        String imageUrl,
        boolean active
) {
}
