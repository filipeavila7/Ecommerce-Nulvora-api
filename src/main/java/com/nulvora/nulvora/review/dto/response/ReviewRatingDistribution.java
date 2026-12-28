package com.nulvora.nulvora.review.dto.response;

public record ReviewRatingDistribution(
        Integer rating,
        Long total
) {}