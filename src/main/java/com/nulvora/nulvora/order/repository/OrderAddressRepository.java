package com.nulvora.nulvora.order.repository;

import com.nulvora.nulvora.order.entity.OrderAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {
}
