package com.nulvora.nulvora.shipment.mapper;

import com.nulvora.nulvora.order.mapper.OrderMapper;
import com.nulvora.nulvora.shipment.dto.response.ShipmentResponse;
import com.nulvora.nulvora.shipment.entity.Shipment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = OrderMapper.class)
public interface ShipmentMapper {

    ShipmentResponse toResponse(Shipment shipment);
}
