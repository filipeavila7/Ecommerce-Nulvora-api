package com.nulvora.nulvora.order.service;


import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderExpirationService {

    private final OrderRepository orderRepository;
    private final OrderFailureService orderFailureService;

    @Scheduled(fixedDelay = 60000)
    public void expirePendingOrders() {

        List<Long> expiredOrderIds =
                orderRepository.findExpiredPendingOrderIds(
                        OrderStatus.PENDING,
                        LocalDateTime.now()
                );

        for (Long orderId : expiredOrderIds) {
            orderFailureService.expireOrder(orderId);
        }
    }
}