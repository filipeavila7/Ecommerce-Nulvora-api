package com.nulvora.nulvora.review.mapper;

import com.nulvora.nulvora.review.dto.response.ReviewResponse;
import com.nulvora.nulvora.review.entity.Review;
import com.nulvora.nulvora.reviewImg.entity.ReviewImg;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import com.nulvora.nulvora.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReviewMapper {

    private final UserMapper userMapper;

    public ReviewResponse toReviewResponse(Review review){
        return new ReviewResponse(
                review.getRating(),
                review.getComment(),
                userMapper.toUserResponse(review.getUser()),
                review.getReviewImgs()
                        .stream()
                        .map(img -> MediaUtils.toPublicUrl(img.getImageUrl())
                ).toList()

        );
    }
}
