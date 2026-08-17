package com.checkout.payment.gateway.exception;

public class BankUnavailableException extends EventProcessingException {

  public BankUnavailableException(String message, Throwable cause) {
    super(message, cause);
  }
}
