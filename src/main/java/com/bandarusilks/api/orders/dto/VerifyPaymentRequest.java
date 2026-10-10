package com.bandarusilks.api.orders.dto;

/** Fields Razorpay Checkout.js hands back to the frontend after a successful payment. */
public record VerifyPaymentRequest(
        Long orderId,
        String razorpayOrderId,
        String razorpayPaymentId,
        String razorpaySignature) {
}
