package com.nulvora.nulvora.order.service;

import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.order.repository.OrderRepository;
import com.nulvora.nulvora.payment.entity.Payment;
import com.nulvora.nulvora.payment.entity.PaymentStatus;
import com.nulvora.nulvora.payment.repository.PaymentRepository;
import com.nulvora.nulvora.productVariant.service.ProductVariantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderFailureService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductVariantService productVariantService;

    @Transactional
    public void handlePaymentInitializationFailure(Long orderId) {

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Pedido não encontrado."
                ));

        // Só devolve o estoque se o pedido ainda estiver pendente.
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        Payment payment = paymentRepository.findByOrderIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Pagamento não encontrado."
                ));

        // Não altera um pagamento que já foi aprovado.
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return;
        }

        // Devolve o estoque reservado.
        productVariantService.restoreStock(order.getOrderItems());

        // Atualiza os status.
        order.setStatus(OrderStatus.PAYMENT_FAILED);
        payment.setStatus(PaymentStatus.FAILED);

        orderRepository.save(order);
        paymentRepository.save(payment);
    }


    @Transactional
    public void expireOrder(Long orderId) {

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Pedido não encontrado."
                ));

        // Confere novamente, pois o pedido pode ter sido pago
        // enquanto o agendador estava buscando os IDs.
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        if (order.getStockReservationExpiresAt().isAfter(LocalDateTime.now())) {
            return;
        }

        Payment payment = paymentRepository.findByOrderIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Pagamento não encontrado."
                ));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            return;
        }

        // Devolve o estoque.
        productVariantService.restoreStock(order.getOrderItems());

        // Atualiza os status.
        order.setStatus(OrderStatus.EXPIRED);
        payment.setStatus(PaymentStatus.CANCELED);

        orderRepository.save(order);
        paymentRepository.save(payment);
    }
}