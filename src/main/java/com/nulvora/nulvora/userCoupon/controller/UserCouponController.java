package com.nulvora.nulvora.userCoupon.controller;

import com.nulvora.nulvora.userCoupon.dto.response.UserCouponResponse;
import com.nulvora.nulvora.userCoupon.service.UserCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user-coupon")
public class UserCouponController {
    private final UserCouponService userCouponService;

    // resgatr cupom
    @PostMapping("/{couponId}/assign")
    public ResponseEntity<UserCouponResponse> createUserCoupon(
            @PathVariable Long couponId
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userCouponService.createUserCoupon(couponId));
    }

    @GetMapping("/my-coupons")
    public ResponseEntity<Page<UserCouponResponse>> getMyCoupons(
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return ResponseEntity.ok(userCouponService.getMyCoupons(pageable));
    }
}
