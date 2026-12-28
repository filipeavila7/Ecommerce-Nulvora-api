package com.nulvora.nulvora.review.service;

import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderItens.repository.OrderItemRepository;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.review.dto.request.ReviewRequest;
import com.nulvora.nulvora.review.dto.response.ReviewRatingDistribution;
import com.nulvora.nulvora.review.dto.response.ReviewRatingSummary;
import com.nulvora.nulvora.review.dto.response.ReviewResponse;
import com.nulvora.nulvora.review.entity.Review;
import com.nulvora.nulvora.review.mapper.ReviewMapper;
import com.nulvora.nulvora.review.repository.ReviewRepository;
import com.nulvora.nulvora.reviewImg.service.ReviewImgService;
import com.nulvora.nulvora.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final OrderItemRepository orderItemRepository;
    private final GlobalHelperService globalHelperService;
    private final ReviewImgService reviewImgService;
    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;


    // cria uma review para um pedido chegado
    @Transactional
    public ReviewResponse createReview(ReviewRequest request, Long productId){
        User loggedUser = globalHelperService.getLoggedUser();

        // valida se o produto esta disponível
        Product product = globalHelperService.getActiveProductOrThrow(productId);

        // valida as condições antes de realizar uma review
        validadeReviewConditions(productId);

        // cria a review
        Review review = new Review();
        review.setComment(request.comment());
        review.setRating(request.rating());
        review.setProduct(product);
        review.setUser(loggedUser);

        // adicionar imagens
        if (request.imagesUrls() != null && !request.imagesUrls().isEmpty()){
            reviewImgService.createReviewImages(review, request.imagesUrls());
        }

        reviewRepository.save(review);

        return reviewMapper.toReviewResponse(review);
    }

    // get de reviews ja com filtro por quantidade de estrelas
    public Page<ReviewResponse> getProductReviews(Long productId, Integer rating, Pageable pageable){
        return reviewRepository.findReviews(productId, rating, pageable)
                .map(reviewMapper::toReviewResponse);

    }

    // calcular a media das notas das reviews
    public ReviewRatingSummary getRatingSummary(Long productId) {

        Double average = reviewRepository.getAverageRating(productId);
        Long total = reviewRepository.countByProductId(productId);

        List<ReviewRatingDistribution> distribution =
                reviewRepository.getRatingDistribution(productId);

        return new ReviewRatingSummary(
                average != null ? average : 0.0,
                total,
                distribution
        );
    }

    // validar se o usuario pode fazer uma review, somente em pedidos entregues
    private void validadeReviewConditions(Long productId){
        User loggedUser = globalHelperService.getLoggedUser();

        boolean hasPurchased = orderItemRepository
                .existsByOrderUserIdAndProductVariantProductIdAndOrderStatus(
                        loggedUser.getId(),
                        productId,
                        OrderStatus.DELIVERED
                );

        if (!hasPurchased) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você precisa ter recebido esse produto para avaliá-lo."
            );
        }


    }



}
