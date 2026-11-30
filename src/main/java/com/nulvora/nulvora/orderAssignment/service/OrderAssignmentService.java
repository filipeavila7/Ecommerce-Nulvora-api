package com.nulvora.nulvora.orderAssignment.service;

import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderStatus;
import com.nulvora.nulvora.orderAssignment.entity.OrderAssignment;
import com.nulvora.nulvora.orderAssignment.repository.OrderAssignmentRepository;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.user.entity.UserRole;
import com.nulvora.nulvora.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class OrderAssignmentService {

    private final OrderAssignmentRepository orderAssignmentRepository;
    private final UserRepository userRepository;

    // atribuir pedidos a um admin automaticamente
    public void assignOrder(Order order) {

        Optional<User> adminOptional = findAvailableAdmin();

        if (adminOptional.isEmpty()) {
            return;
        }

        OrderAssignment assignment = new OrderAssignment();

        assignment.setOrder(order);
        assignment.setAdmin(adminOptional.get());
        assignment.setAssignedAt(Instant.now());

        orderAssignmentRepository.save(assignment);
    }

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
}