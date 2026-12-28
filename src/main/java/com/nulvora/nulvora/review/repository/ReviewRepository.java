package com.nulvora.nulvora.review.repository;

import com.nulvora.nulvora.review.dto.response.ReviewRatingDistribution;
import com.nulvora.nulvora.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProductId(Long productId);


    @Query("""
    SELECT AVG(r.rating)
    FROM Review r
    WHERE r.product.id = :productId
""")
    Double getAverageRating(Long productId);

    Long countByProductId(Long productId);

    @Query("""
    SELECT new com.nulvora.nulvora.review.dto.response.ReviewRatingDistribution(
        r.rating,
        COUNT(r)
    )
    FROM Review r
    WHERE r.product.id = :productId
    GROUP BY r.rating
    ORDER BY r.rating DESC
""")
    List<ReviewRatingDistribution> getRatingDistribution(Long productId);




    @Query("""
    SELECT r
    FROM Review r
    WHERE r.product.id = :productId
    AND (:rating IS NULL OR r.rating = :rating)
""")
    Page<Review> findReviews(
            Long productId,
            Integer rating,
            Pageable pageable
    );
}
