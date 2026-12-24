package com.nulvora.nulvora.payment.repository;

import com.nulvora.nulvora.payment.entity.Payment;
import com.nulvora.nulvora.payment.entity.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    public interface PaymentCheckoutProjection {
        Long getOrderId();
        String getCheckoutUrl();
    }


    @Query("""
    SELECT p.order.id AS orderId, p.checkoutUrl AS checkoutUrl
    FROM Payment p
    WHERE p.order.id IN :orderIds
    ORDER BY p.createdAt DESC
""")
    List<PaymentCheckoutProjection> findCheckoutUrlsByOrderIds(
            @Param("orderIds") List<Long> orderIds
    );



    Optional<Payment> findFirstByOrderIdOrderByCreatedAtDesc(Long orderId);

    // localizar o pagamento a partir da sessão do Checkout.
    Optional<Payment> findByStripeCheckoutSessionId(String sessionId);

    Optional<Payment> findByOrderId(Long orderId);

    // localizar pelo identificador da operação financeira.
    Optional<Payment> findByStripePaymentIntentId(String paymentIntentId);

    // verificar se já existe um pagamento com determinado status para o pedido.
    boolean existsByOrderIdAndStatus(Long orderId, PaymentStatus status);

    @Query("""
    SELECT p.order.id
    FROM Payment p
    WHERE p.stripeCheckoutSessionId = :sessionId
""")
    Optional<Long> findOrderIdByStripeCheckoutSessionId(
            @Param("sessionId") String sessionId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p
    FROM Payment p
    WHERE p.stripeCheckoutSessionId = :sessionId
""")
    Optional<Payment> findByStripeCheckoutSessionIdWithLock(
            @Param("sessionId") String sessionId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p
    FROM Payment p
    WHERE p.order.id = :orderId
""")
    Optional<Payment> findByOrderIdWithLock(
            @Param("orderId") Long orderId
    );
}
