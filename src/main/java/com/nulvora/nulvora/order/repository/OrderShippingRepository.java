package com.nulvora.nulvora.order.repository;

import com.nulvora.nulvora.order.entity.OrderShipping;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderShippingRepository extends JpaRepository<OrderShipping, Long> {
}
