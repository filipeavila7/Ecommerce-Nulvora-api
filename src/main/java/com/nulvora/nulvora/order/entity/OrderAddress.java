package com.nulvora.nulvora.order.entity;

import com.nulvora.nulvora.address.dto.response.AddressResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_addresses")
public class OrderAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String zipCode;
    private String street;
    private String number;
    private String complement;
    private String neighborhood;
    private String city;
    private String state;

    public static OrderAddress from(AddressResponse response) {
        return OrderAddress.builder()
                .street(response.street())
                .number(response.number())
                .neighborhood(response.neighborhood())
                .city(response.city())
                .state(response.state())
                .zipCode(response.zipCode())
                .complement(response.complement())
                .build();
    }
}