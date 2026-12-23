package com.nulvora.nulvora.order.entity;

import com.nulvora.nulvora.api.melhorEnvio.dto.ShippingOptionResponse;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderShipping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String carrierName;
    private String carrierLogo;
    private String serviceName;


    private BigDecimal shippingCost;

    private Integer deliveryTime;


    public static OrderShipping from(ShippingOptionResponse response) {
        return OrderShipping.builder()
                .carrierName(response.company())
                .carrierLogo(response.companyPicture())
                .serviceName(response.name())
                .shippingCost(response.price())
                .deliveryTime(response.deliveryTime())
                .build();
    }
}