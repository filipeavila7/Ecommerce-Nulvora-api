package com.nulvora.nulvora.review.dto.response;

import com.nulvora.nulvora.user.dto.response.UserResponse;

import java.util.List;


public record ReviewResponse(
        Integer rating,
        String comment,
        UserResponse user,
        List<String> imageUrls
) {
}
