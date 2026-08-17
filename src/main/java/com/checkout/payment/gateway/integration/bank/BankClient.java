package com.checkout.payment.gateway.integration.bank;

import com.checkout.payment.gateway.exception.BankUnavailableException;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentRequest;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Component
public class BankClient {

  private final RestTemplate restTemplate;
  private final String paymentsUrl;

  public BankClient(
      RestTemplate restTemplate,
      @Value("${bank.base-url}") String baseUrl,
      @Value("${bank.payments-path}") String paymentsPath) {

    this.restTemplate = restTemplate;
    this.paymentsUrl = baseUrl + paymentsPath;
  }

  public BankPaymentResponse processPayment(BankPaymentRequest request) {
    try {
      return restTemplate.postForObject(
          paymentsUrl,
          request,
          BankPaymentResponse.class
      );
    } catch (HttpServerErrorException.ServiceUnavailable | ResourceAccessException ex) {
      throw new BankUnavailableException("Acquiring bank is unavailable", ex);
    }
  }
}
