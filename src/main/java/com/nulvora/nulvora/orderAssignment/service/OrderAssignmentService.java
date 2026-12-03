package com.nulvora.nulvora.orderAssignment.service;

import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderAssignment.dto.response.OrderAssignedResponse;
import com.nulvora.nulvora.orderAssignment.entity.OrderAssignment;
import com.nulvora.nulvora.orderAssignment.mapper.OrderAssignmentMapper;
import com.nulvora.nulvora.orderAssignment.repository.OrderAssignmentRepository;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.user.entity.UserRole;
import com.nulvora.nulvora.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class OrderAssignmentService {

    private final OrderAssignmentRepository orderAssignmentRepository;
    private final UserRepository userRepository;
    private final GlobalHelperService globalHelperService;
    private final OrderAssignmentMapper orderAssignedMapper;

    // TODO - faltando criar os endpoints
    // TODO - futuramente criar notificações de ocorrência caso o prazo vence
    // TODO - a notificação deve ser enviada para o usuario atribuido do pedido e o superAdmin

    // get de todos os pedidos pendentes atribuidos ao admin
    public Page<OrderAssignedResponse> getMyAssignedOrders(Pageable pageable) {

        User admin = globalHelperService.getLoggedUser();

        Page<OrderAssignment> assignments =
                orderAssignmentRepository
                        .findAllByAdminIdAndUnassignedAtIsNull(
                                admin.getId(),
                                pageable
                        );

        return assignments.map(orderAssignedMapper::toResponse);
    }

    // finalizar pedido atribuido
    @Transactional
    public void finishAssignment(Long orderId) {

        User admin = globalHelperService.getLoggedUser();

        OrderAssignment assignment = orderAssignmentRepository
                .findByOrderIdAndAdminIdAndUnassignedAtIsNull(
                        orderId,
                        admin.getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Você não possui uma atribuição ativa para este pedido."
                ));

        assignment.setUnassignedAt(Instant.now());
    }

    // atribuir pedidos a um admin automaticamente
    public void assignOrder(Order order) {

        // pega o adminstrador escolhido
        Optional<User> adminOptional = findAvailableAdmin();

        // caso não ache admins, para o metodo
        if (adminOptional.isEmpty()) {
            return;
        }

        // atribui o pedido ao admin
        OrderAssignment assignment = new OrderAssignment();

        assignment.setOrder(order);

        Instant now = Instant.now();

        assignment.setAdmin(adminOptional.get());
        assignment.setAssignedAt(now);

        // 5 dias uteis para atribuir o pedido
        assignment.setDeadlineAt(now.plus(5, ChronoUnit.DAYS));

        orderAssignmentRepository.save(assignment);

        // altera o status do pedido
        order.setStatus(OrderStatus.PROCESSING);
    }

    // retornar usuario admin com menos pedidos incompletos atribuidos
    public Optional<User> findAvailableAdmin() {

        // pega todods os admins
        List<User> admins = userRepository.findAllByRole(
                UserRole.ADMIN
        );

        // percorrer eles
        return admins.stream()
                // pega o admin com a menor quantidade de atribuições e orderStatus do tipo processing e paid
                .min(Comparator.comparingLong(admin ->
                        orderAssignmentRepository.countPendingOrdersByAdmin(
                                admin.getId(),
                                List.of(
                                        OrderStatus.PROCESSING,
                                        OrderStatus.PAID
                                )
                        )
                ));
    }


    // validar usuario atribuido ao pedido
    public void validateAdminAssignment(Long orderId) {

        User admin = globalHelperService.getLoggedUser();

        boolean isAssigned = orderAssignmentRepository
                .existsByOrderIdAndAdminIdAndUnassignedAtIsNull(
                        orderId,
                        admin.getId()
                );

        if (!isAssigned) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não possui atribuição ativa para este pedido."
            );
        }
    }
}