package com.bandarusilks.api.orders.dto;

/**
 * Returned after creating an order server-side: the frontend feeds this
 * straight into the Razorpay Checkout.js widget.
 */
public record CreateOrderResponse(
        Long orderId,
        String orderNumber,
        String razorpayOrderId,
        long amountInPaise,
        String currency,
        String razorpayKeyId) {
}
