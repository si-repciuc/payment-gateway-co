package com.checkout.payment.gateway.exception;

public class PaymentNotFoundException extends EventProcessingException {

  public PaymentNotFoundException(String message) {
    super(message);
  }
}