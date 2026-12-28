package com.nulvora.nulvora.review.controller;

import com.nulvora.nulvora.review.dto.response.ReviewResponse;
import com.nulvora.nulvora.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;


    @GetMapping("/product/{productId}/reviews")
    public ResponseEntity<Page<ReviewResponse>> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(required = false) Integer rating,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                reviewService.getProductReviews(productId, rating, pageable)
        );
    }
}
