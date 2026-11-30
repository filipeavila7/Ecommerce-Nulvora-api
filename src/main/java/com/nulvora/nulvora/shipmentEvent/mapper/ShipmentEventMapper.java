package com.nulvora.nulvora.shipmentEvent.mapper;

import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;
import com.nulvora.nulvora.shipmentEvent.entity.ShipmentEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShipmentEventMapper {

    ShipmentEventResponse toResponse(ShipmentEvent shipmentEvent);
}
