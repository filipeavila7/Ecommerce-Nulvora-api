package com.nulvora.nulvora.reviewImg.service;

import com.nulvora.nulvora.review.entity.Review;
import com.nulvora.nulvora.reviewImg.entity.ReviewImg;
import com.nulvora.nulvora.reviewImg.repository.ReviewImgRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewImgService {

    // criar imagens para as reviews
    public void createReviewImages(Review review, List<String> imagesUrls){

        imagesUrls.forEach(
                img ->{
                    ReviewImg reviewImg = new ReviewImg();
                    reviewImg.setImageUrl(img);
                    reviewImg.setReview(review);

                    review.getReviewImgs().add(reviewImg);
                }
        );

    }
}
