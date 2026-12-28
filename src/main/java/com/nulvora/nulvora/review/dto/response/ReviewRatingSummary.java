package com.nulvora.nulvora.review.dto.response;

import java.util.List;

public record ReviewRatingSummary(
        Double averageRating,
        Long totalReviews,
        List<ReviewRatingDistribution> distribution
) {}