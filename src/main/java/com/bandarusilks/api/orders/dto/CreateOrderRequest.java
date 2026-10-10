package com.bandarusilks.api.orders.dto;

/**
 * Either {@code addressId} (an existing saved address) or {@code newAddress}
 * (an inline address to save and ship to) must be provided.
 */
public record CreateOrderRequest(Long addressId, AddressDto newAddress) {
}
