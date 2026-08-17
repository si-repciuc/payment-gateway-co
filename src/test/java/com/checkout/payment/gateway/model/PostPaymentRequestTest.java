package com.checkout.payment.gateway.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PostPaymentRequestTest {

  @Test
  void toStringShouldMaskCardNumberAndExcludeCvv() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber("2222405343248877");
    request.setExpiryMonth(4);
    request.setExpiryYear(2028);
    request.setCurrency("GBP");
    request.setAmount(1050L);
    request.setCvv("123");

    String result = request.toString();

    assertTrue(result.contains("****8877"));

    assertFalse(result.contains("2222405343248877"));
    assertFalse(result.contains("123"));
  }

  @Test
  void toStringShouldHandleMissingCardNumberSafely() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber(null);

    String result = request.toString();

    assertNotNull(result);
    assertTrue(result.contains("****"));
  }
}
