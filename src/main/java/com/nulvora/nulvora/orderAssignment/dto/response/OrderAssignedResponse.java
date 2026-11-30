package com.nulvora.nulvora.orderAssignment.dto.response;

import com.nulvora.nulvora.order.dto.response.OrderResponse;
import com.nulvora.nulvora.user.dto.response.UserResponse;

import java.time.Instant;

public record OrderAssignedResponse(
        Long id,
        UserResponse assignedBy,
        Instant assignedAt,
        Instant deadlineAt,
        OrderResponse order
) {
}
