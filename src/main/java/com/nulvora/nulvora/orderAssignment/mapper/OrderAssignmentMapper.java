package com.nulvora.nulvora.orderAssignment.mapper;

import com.nulvora.nulvora.order.mapper.OrderMapper;
import com.nulvora.nulvora.orderAssignment.dto.response.OrderAssignedResponse;
import com.nulvora.nulvora.orderAssignment.entity.OrderAssignment;
import com.nulvora.nulvora.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {OrderMapper.class, UserMapper.class}
)
public interface OrderAssignmentMapper {

    @Mapping(target = "order", source = "order")
    OrderAssignedResponse toResponse(OrderAssignment assignment);
}