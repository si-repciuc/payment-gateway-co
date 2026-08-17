package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentResponse {
  private UUID id;
  private PaymentStatus status;
  private String cardNumberLastFour;
  private Integer expiryMonth;
  private Integer expiryYear;
  private String currency;
  private Long amount;

  @Override
  public String toString() {
    return "PaymentResponse{"
        + "id="
        + id
        + ", status="
        + status
        + ", cardNumberLastFour="
        + cardNumberLastFour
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
}
