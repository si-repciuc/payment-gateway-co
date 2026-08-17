package com.checkout.payment.gateway.exception;

public class InvalidPaymentRequestException extends EventProcessingException {

  public InvalidPaymentRequestException(String message) {
    super(message);
  }
}
