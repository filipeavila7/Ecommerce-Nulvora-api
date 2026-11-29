package com.nulvora.nulvora.shipment.entity;

public enum ShipmentStatus {
    PREPARING,
    IN_TRANSIT,
    AT_DISTRIBUTION_CENTER,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELIVERY_FAILED,
    RETURNED,
    CANCELED
}
