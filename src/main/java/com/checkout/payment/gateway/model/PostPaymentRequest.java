package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostPaymentRequest {

  @JsonProperty("card_number")
  private String cardNumber;

  @JsonProperty("expiry_month")
  private Integer expiryMonth;

  @JsonProperty("expiry_year")
  private Integer expiryYear;

  private String currency;
  private Long amount;
  private String cvv;

  @Override
  public String toString() {
    return "PostPaymentRequest{"
        + "cardNumber='"
        + maskCardNumber(cardNumber)
        + '\''
        + ", expiryMonth="
        + expiryMonth
        + ", expiryYear="
        + expiryYear
        + ", currency='"
        + currency
        + '\''
        + ", amount="
        + amount
        + '}';
  }

  private String maskCardNumber(String cardNumber) {
    if (cardNumber == null || cardNumber.length() < 4) {
      return "****";
    }

    return "****" + cardNumber.substring(cardNumber.length() - 4);
  }
}
