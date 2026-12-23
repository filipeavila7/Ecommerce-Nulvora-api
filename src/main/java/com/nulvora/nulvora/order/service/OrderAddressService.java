package com.nulvora.nulvora.order.service;

import com.nulvora.nulvora.checkout.dto.response.CheckoutShippingResponse;
import com.nulvora.nulvora.order.entity.Order;
import com.nulvora.nulvora.order.entity.OrderAddress;
import com.nulvora.nulvora.order.entity.OrderShipping;
import com.nulvora.nulvora.order.repository.OrderAddressRepository;
import com.nulvora.nulvora.order.repository.OrderShippingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderAddressService {
    private final OrderAddressRepository orderAddressRepository;
    private final OrderShippingRepository orderShippingRepository;

    public void createAddressSnapShot(CheckoutShippingResponse shippingInformations, Order order) {
        OrderAddress orderAddress = OrderAddress.from(shippingInformations.address());
        OrderShipping orderShipping = OrderShipping.from(shippingInformations.shipping());

        orderAddressRepository.save(orderAddress);
        orderShippingRepository.save(orderShipping);

        order.setAddress(orderAddress);
        order.setShipping(orderShipping);
    }


}
