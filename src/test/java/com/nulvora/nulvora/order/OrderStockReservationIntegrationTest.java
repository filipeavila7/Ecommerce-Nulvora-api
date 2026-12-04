package com.nulvora.nulvora.order;

import com.nulvora.nulvora.TestEnvironment;
import com.nulvora.nulvora.order.dto.request.OrderRequest;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.order.repository.OrderRepository;
import com.nulvora.nulvora.order.service.OrderCreationService;
import com.nulvora.nulvora.order.service.OrderFailureService;
import com.nulvora.nulvora.orderItens.dto.request.OrderItemRequest;
import com.nulvora.nulvora.payment.entity.Payment;
import com.nulvora.nulvora.payment.entity.PaymentStatus;
import com.nulvora.nulvora.payment.repository.PaymentRepository;
import com.nulvora.nulvora.product.entity.Product;
import com.nulvora.nulvora.product.repository.ProductRepository;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.productVariant.repository.ProductVariantRepository;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestEnvironment.class)
@Transactional
class OrderStockReservationIntegrationTest {

    @Autowired private OrderCreationService orderCreationService;
    @Autowired private OrderFailureService orderFailureService;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ProductVariantRepository productVariantRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldRestoreReservedStockAndCancelPaymentWhenOrderExpires() {
        int initialStock = 8;
        int requestedQuantity = 3;
        ProductVariant variant = createVariantWithStock(initialStock);
        OrderRequest request = new OrderRequest(
                List.of(new OrderItemRequest(variant.getId(), requestedQuantity)),
                null
        );

        Payment createdPayment = orderCreationService.createOrder(request);
        Long orderId = createdPayment.getOrder().getId();

        entityManager.flush();
        entityManager.clear();

        assertEquals(initialStock - requestedQuantity,
                productVariantRepository.findById(variant.getId()).orElseThrow().getStockQuantity());

        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStockReservationExpiresAt(LocalDateTime.now().minusMinutes(1));
        orderRepository.save(order);
        entityManager.flush();
        entityManager.clear();

        orderFailureService.expireOrder(orderId);
        entityManager.flush();
        entityManager.clear();

        Order expiredOrder = orderRepository.findById(orderId).orElseThrow();
        Payment canceledPayment = paymentRepository.findByOrderId(orderId).orElseThrow();
        int restoredStock = productVariantRepository.findById(variant.getId()).orElseThrow().getStockQuantity();

        assertEquals(OrderStatus.EXPIRED, expiredOrder.getStatus());
        assertEquals(PaymentStatus.CANCELED, canceledPayment.getStatus());
        assertEquals(initialStock, restoredStock);
    }

    @Test
    void shouldNotRestoreStockWhenExpiredOrderWasAlreadyPaid() {
        int initialStock = 8;
        int requestedQuantity = 3;
        ProductVariant variant = createVariantWithStock(initialStock);
        Payment createdPayment = orderCreationService.createOrder(new OrderRequest(
                List.of(new OrderItemRequest(variant.getId(), requestedQuantity)), null
        ));
        Long orderId = createdPayment.getOrder().getId();

        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.PAID);
        order.setStockReservationExpiresAt(LocalDateTime.now().minusMinutes(1));
        Payment payment = paymentRepository.findByOrderId(orderId).orElseThrow();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        entityManager.flush();
        entityManager.clear();

        orderFailureService.expireOrder(orderId);
        entityManager.flush();
        entityManager.clear();

        assertEquals(OrderStatus.PAID, orderRepository.findById(orderId).orElseThrow().getStatus());
        assertEquals(PaymentStatus.SUCCEEDED, paymentRepository.findByOrderId(orderId).orElseThrow().getStatus());
        assertEquals(initialStock - requestedQuantity,
                productVariantRepository.findById(variant.getId()).orElseThrow().getStockQuantity());
    }

    private ProductVariant createVariantWithStock(int stock) {
        String suffix = UUID.randomUUID().toString();
        User user = new User();
        user.setEmail("order-stock-" + suffix + "@example.test");
        user.setPassword("test-password");
        user.setName("Order stock integration test");
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), "", List.of())
        );

        Product product = new Product();
        product.setName("Integration product " + suffix);
        product.setDescription("Product for order stock integration test");
        product.setImageUrl("https://example.test/product.png");
        product.setActive(true);
        product = productRepository.save(product);

        ProductVariant variant = new ProductVariant();
        variant.setSku("TEST-" + suffix);
        variant.setName("Integration variant");
        variant.setPrice(new BigDecimal("12.50"));
        variant.setStockQuantity(stock);
        variant.setDefaultVariant(true);
        variant.setActive(true);
        variant.setProduct(product);
        return productVariantRepository.save(variant);
    }
}
