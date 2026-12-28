package com.nulvora.nulvora.order.mapper;


import com.nulvora.nulvora.coupon.mapper.CouponMapper;
import com.nulvora.nulvora.order.dto.response.*;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderAddress;
import com.nulvora.nulvora.order.entity.OrderShipping;
import com.nulvora.nulvora.orderItens.dto.response.OrderItemResponse;
import com.nulvora.nulvora.orderItens.entity.OrderItem;
import com.nulvora.nulvora.productImg.entity.ProductImg;
import com.nulvora.nulvora.shipmentEvent.dto.response.ShipmentEventResponse;
import com.nulvora.nulvora.upload.utils.MediaUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = CouponMapper.class, imports = MediaUtils.class)
public interface OrderMapper {

    @Mapping(target = "checkoutUrl", source = "checkoutUrl")
    OrderResponse toOrderResponse(Order order, String checkoutUrl);

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "checkoutUrl", source = "checkoutUrl")
    @Mapping(target = "shipmentEvent", source = "shipmentEvent")
    @Mapping(target = "status", source = "order.status")
    OrderDetailsResponse toOrderDetailsResponse(Order order, String checkoutUrl, ShipmentEventResponse shipmentEvent);

    @Mapping(target = "checkoutUrl", source = "checkoutUrl")
    OrderCheckoutResponse toOrderCheckoutResponse(Order order, String checkoutUrl);

    @Mapping(
            target = "imageUrl",
            expression = "java(MediaUtils.toPublicUrl(getPrimaryImageUrl(orderItem.getProductVariant().getProductImgs())))"
    )
    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productName", source = "productVariant.product.name")
    @Mapping(target = "variantName", source = "productVariant.name")
    @Mapping(target = "sku", source = "productVariant.sku")
    OrderItemResponse toOrderItemResponse(OrderItem orderItem);


    OrderAddressResponse toOrderAddressResponse(OrderAddress orderAddress);

    OrderShippingResponse toOrderShippingResponse(OrderShipping orderShipping);

    default String getPrimaryImageUrl(List<ProductImg> images) {
        return images.stream()
                .filter(ProductImg::isPrimary)
                .map(ProductImg::getImageUrl)
                .findFirst()
                .orElse(null);
    }
}
