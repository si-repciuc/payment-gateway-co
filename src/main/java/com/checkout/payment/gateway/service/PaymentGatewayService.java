package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.PaymentNotFoundException;
import com.checkout.payment.gateway.integration.bank.BankClient;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentRequest;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentResponse;
import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.validation.PaymentRequestValidator;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayService.class);

  private final PaymentsRepository paymentsRepository;
  private final PaymentRequestValidator paymentRequestValidator;
  private final BankClient bankClient;

  public PaymentGatewayService(
      PaymentsRepository paymentsRepository,
      PaymentRequestValidator paymentRequestValidator,
      BankClient bankClient) {

    this.paymentsRepository = paymentsRepository;
    this.paymentRequestValidator = paymentRequestValidator;
    this.bankClient = bankClient;
  }

  public PaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to payment with ID {}", id);
    return paymentsRepository
        .get(id)
        .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + id));
  }

  public PaymentResponse processPayment(PostPaymentRequest paymentRequest) {
    paymentRequestValidator.validate(paymentRequest);

    String currencyCode = paymentRequest.getCurrency().toUpperCase(Locale.ROOT);

    BankPaymentRequest bankRequest =
        createBankPaymentRequest(paymentRequest, currencyCode);

    BankPaymentResponse bankResponse =
        bankClient.processPayment(bankRequest);

    PaymentResponse paymentResponse =
        createPaymentResponse(paymentRequest, currencyCode, bankResponse);

    paymentsRepository.add(paymentResponse);

    return paymentResponse;
  }

  private BankPaymentRequest createBankPaymentRequest(
      PostPaymentRequest paymentRequest, String currencyCode) {

    BankPaymentRequest bankRequest = new BankPaymentRequest();

    bankRequest.setCardNumber(paymentRequest.getCardNumber());
    bankRequest.setExpiryDate(
        createExpiryDate(paymentRequest.getExpiryMonth(), paymentRequest.getExpiryYear()));
    bankRequest.setCurrency(currencyCode);
    bankRequest.setAmount(paymentRequest.getAmount());
    bankRequest.setCvv(paymentRequest.getCvv());

    return bankRequest;
  }

  private String createExpiryDate(Integer month, Integer year) {
    return String.format("%02d/%d", month, year);
  }

  private PaymentResponse createPaymentResponse(
      PostPaymentRequest paymentRequest,
      String currencyCode,
      BankPaymentResponse bankResponse) {

    PaymentResponse paymentResponse = new PaymentResponse();

    paymentResponse.setId(UUID.randomUUID());
    paymentResponse.setStatus(getPaymentStatus(bankResponse));
    paymentResponse.setCardNumberLastFour(getLastFourDigits(paymentRequest.getCardNumber()));
    paymentResponse.setExpiryMonth(paymentRequest.getExpiryMonth());
    paymentResponse.setExpiryYear(paymentRequest.getExpiryYear());
    paymentResponse.setCurrency(currencyCode);
    paymentResponse.setAmount(paymentRequest.getAmount());

    return paymentResponse;
  }

  private PaymentStatus getPaymentStatus(BankPaymentResponse bankResponse) {
    return bankResponse.isAuthorized() ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;
  }

  private String getLastFourDigits(String cardNumber) {
    return cardNumber.substring(cardNumber.length() - 4);
  }
}
