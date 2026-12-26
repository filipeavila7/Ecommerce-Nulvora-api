
package com.nulvora.nulvora.order.service;

import com.nulvora.nulvora.api.stripe.dto.response.StripeCheckoutResponse;
import com.nulvora.nulvora.coupon.entity.Coupon;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.dto.request.OrderRequest;
import com.nulvora.nulvora.order.dto.response.OrderCheckoutResponse;
import com.nulvora.nulvora.order.dto.response.OrderDetailsResponse;
import com.nulvora.nulvora.order.dto.response.OrderResponse;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.order.mapper.OrderMapper;
import com.nulvora.nulvora.order.repository.OrderRepository;
import com.nulvora.nulvora.orderAssignment.service.OrderAssignmentService;
import com.nulvora.nulvora.payment.entity.Payment;
import com.nulvora.nulvora.payment.repository.PaymentRepository;
import com.nulvora.nulvora.payment.service.PaymentService;
import com.nulvora.nulvora.shipment.service.ShipmentService;
import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;
import com.nulvora.nulvora.shipmentEvent.service.ShipmentEventService;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.userCoupon.entity.UserCoupon;
import com.nulvora.nulvora.userCoupon.service.UserCouponService;
import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final GlobalHelperService globalHelperService;
    private final PaymentRepository paymentRepository;
    private final OrderMapper orderMapper;
    private final UserCouponService userCouponService;
    private final PaymentService paymentService;
    private final OrderAssignmentService orderAssignmentService;
    private final ShipmentService shipmentService;
    private final OrderCreationService orderCreationService;
    private final OrderFailureService orderFailureService;
    private final ShipmentEventService shipmentEventService;


    public OrderCheckoutResponse createOrder(OrderRequest request)
            throws StripeException {

        // Cria o pedido e o pagamento dentro de uma transação.
        // Quando retornar, o commit já terá acontecido.
        Payment payment = orderCreationService.createOrder(request);

        try {

            // Inicializa o pagamento fora da transação de criação.
            StripeCheckoutResponse checkout =
                    paymentService.initializePayment(payment);


            return orderMapper.toOrderCheckoutResponse(
                    payment.getOrder(),
                    checkout.checkoutUrl()
            );

        } catch (StripeException exception) {

            orderFailureService.handlePaymentInitializationFailure(
                    payment.getOrder().getId()
            );
            throw exception;
        }
    }

    // get de todos os pedidos do usuario
    public Page<OrderResponse> getUserOrders(Pageable pageable) {

        User loggedUser = globalHelperService.getLoggedUser();

        Page<Order> orders = orderRepository
                .findAllByUserId(loggedUser.getId(), pageable);

        List<Long> pendingOrderIds = orders.getContent()
                .stream()
                .filter(order -> order.getStatus() == OrderStatus.PENDING)
                .map(Order::getId)
                .toList();

        Map<Long, String> checkoutUrls = new HashMap<>();

        if (!pendingOrderIds.isEmpty()) {
            paymentRepository.findCheckoutUrlsByOrderIds(pendingOrderIds)
                    .forEach(payment ->
                            checkoutUrls.putIfAbsent(
                                    payment.getOrderId(),
                                    payment.getCheckoutUrl()
                            )
                    );
        }

        return orders.map(order ->
                orderMapper.toOrderResponse(
                        order,
                        checkoutUrls.get(order.getId())
                )
        );
    }


    // get de todos os pedidos pelo status
    public Page<OrderResponse> getOrdersByStatus(
            OrderStatus status,
            Pageable pageable
    ) {
        User loggedUser = globalHelperService.getLoggedUser();

        Page<Order> orders = orderRepository
                .findAllByUserIdAndStatus(loggedUser.getId(), status, pageable);

        Map<Long, String> checkoutUrls = new HashMap<>();

        if (status == OrderStatus.PENDING && !orders.isEmpty()) {

            List<Long> orderIds = orders.getContent()
                    .stream()
                    .map(Order::getId)
                    .toList();

            paymentRepository.findCheckoutUrlsByOrderIds(orderIds)
                    .forEach(payment ->
                            checkoutUrls.putIfAbsent(
                                    payment.getOrderId(),
                                    payment.getCheckoutUrl()
                            )
                    );
        }

        return orders.map(order ->
                orderMapper.toOrderResponse(
                        order,
                        checkoutUrls.get(order.getId())
                )
        );
    }

    // enviar pedido
    @Transactional
    public void shipOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido não encontrado."
                ));

        // caso o status do pedido seja diferente de processing
        if (order.getStatus() != OrderStatus.PROCESSING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O pedido não está pronto para ser enviado."
            );
        }

        // finaliza o pedido
        orderAssignmentService.finishAssignment(orderId);

        // atualiza o status
        order.setStatus(OrderStatus.SHIPPED);

        // inicia a simulação do envio
        shipmentService.startShipment(order);
    }

    // detalhes de um pedido pelo orderId
    public OrderDetailsResponse getOrderByOrderId(UUID orderId) {

        User loggedUser = globalHelperService.getLoggedUser();

        Order order = orderRepository
                .findByUserIdAndOrderId(loggedUser.getId(), orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido não encontrado"
                ));

        String checkoutUrl = null;

        // mostrar url de pagar caso o pedido esteja como pending
        if (order.getStatus() == OrderStatus.PENDING) {
            checkoutUrl = paymentRepository
                    .findFirstByOrderIdOrderByCreatedAtDesc(order.getId())
                    .map(Payment::getCheckoutUrl)
                    .orElse(null);
        }

        ShipmentEventResponse shipmentEventResponse = null;

        if (order.getShipment() != null) {
            shipmentEventResponse = shipmentEventService
                    .getLatestShipmentEvent(order.getShipment().getId());
        }

        return orderMapper.toOrderDetailsResponse(order, checkoutUrl, shipmentEventResponse);
    }

    // Valida se o cupom pode ser aplicado
    private UserCoupon validateCouponApplication(Order order, Coupon coupon) {

        // Recupera a relação do usuário com o cupom e valida sua utilização
        UserCoupon userCoupon = userCouponService.validateUseCoupon(coupon.getId());

        // Verifica se o valor mínimo do pedido foi atingido
        if (order.getSubtotal().compareTo(coupon.getMinOrderValue()) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O valor mínimo para utilizar esse cupom não foi atingido."
            );
        }

        // Verifica se o usuário atingiu o limite de utilização
        if (userCoupon.getUsageCount() >= userCoupon.getUsageLimit()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limite de utilização do cupom atingido."
            );
        }

        return userCoupon;
    }

    // Aplica o desconto do cupom
    private void applyCoupon(Order order, Coupon coupon) {

        // Valida aplicação do cupom
        validateCouponApplication(order, coupon);

        // Calcula o desconto de acordo com o tipo do cupom
        BigDecimal discount = switch (coupon.getCouponType()) {

            case ORDER ->
                    calculateDiscount(order.getSubtotal(), coupon)
                            .min(order.getSubtotal());

            case SHIPPING ->
                    calculateDiscount(order.getShippingCost(), coupon)
                            .min(order.getShippingCost());
        };

        // Registra o desconto do cupom
        order.setCouponDiscount(discount);

        // Relaciona o cupom ao pedido
        order.setCoupon(coupon);

        // Recalcula o total
        order.setTotal(
                order.getSubtotal()
                        .add(order.getShippingCost())
                        .subtract(discount)
        );

    }

    // Calcula o desconto de acordo com o tipo configurado
    private BigDecimal calculateDiscount(BigDecimal baseValue, Coupon coupon) {

        return switch (coupon.getDiscountType()) {

            case PERCENTAGE -> baseValue
                    .multiply(coupon.getDiscountValue())
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );

            case FIXED_AMOUNT -> coupon.getDiscountValue()
                    .min(baseValue);
        };
    }
}
