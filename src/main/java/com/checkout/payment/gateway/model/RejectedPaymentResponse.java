package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;

public record RejectedPaymentResponse(PaymentStatus status, String message) {}
