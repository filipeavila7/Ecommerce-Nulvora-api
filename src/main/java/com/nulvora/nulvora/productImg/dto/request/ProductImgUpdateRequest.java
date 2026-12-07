package com.nulvora.nulvora.productImg.dto.request;



public record ProductImgUpdateRequest(
        Long id,

        String imageUrl,

        Boolean isPrimary
) {
}
