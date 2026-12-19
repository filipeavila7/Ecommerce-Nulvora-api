package com.nulvora.nulvora.userCoupon.repository;

import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.userCoupon.entity.UserCoupon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    boolean existsByUserIdAndCouponId(Long userId, Long couponId);


    Optional<UserCoupon> findByUserIdAndCouponId(Long userId, Long CouponId);

    Page<UserCoupon> findByUserId(Long userId, Pageable pageable);
}
