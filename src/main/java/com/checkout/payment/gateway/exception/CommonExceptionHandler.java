package com.checkout.payment.gateway.exception;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.ErrorResponse;
import com.checkout.payment.gateway.model.RejectedPaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class CommonExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(CommonExceptionHandler.class);

  @ExceptionHandler(PaymentNotFoundException.class)
  public ResponseEntity<ErrorResponse> handlePaymentNotFound(PaymentNotFoundException ex) {
    LOG.error("Payment not found", ex);
    return new ResponseEntity<>(
        new ErrorResponse("Payment not found"),
        HttpStatus.NOT_FOUND
    );
  }

  @ExceptionHandler(InvalidPaymentRequestException.class)
  public ResponseEntity<RejectedPaymentResponse> handleInvalidPaymentRequest(
      InvalidPaymentRequestException ex) {

    LOG.error("Invalid payment request", ex);

    return new ResponseEntity<>(
        new RejectedPaymentResponse(PaymentStatus.REJECTED, ex.getMessage()),
        HttpStatus.BAD_REQUEST
    );
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<RejectedPaymentResponse> handleUnreadablePaymentRequest(
      HttpMessageNotReadableException ex) {

    LOG.error("Unable to read payment request", ex);

    return new ResponseEntity<>(
        new RejectedPaymentResponse(PaymentStatus.REJECTED, "Invalid payment request"),
        HttpStatus.BAD_REQUEST
    );
  }

  @ExceptionHandler(BankUnavailableException.class)
  public ResponseEntity<ErrorResponse> handleBankUnavailable(BankUnavailableException ex) {
    LOG.error("Acquiring bank is unavailable", ex);

    return new ResponseEntity<>(
        new ErrorResponse("Acquiring bank is unavailable"),
        HttpStatus.SERVICE_UNAVAILABLE
    );
  }
}
