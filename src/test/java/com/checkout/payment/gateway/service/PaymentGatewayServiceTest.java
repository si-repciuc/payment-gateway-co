package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.exception.PaymentNotFoundException;
import com.checkout.payment.gateway.integration.bank.BankClient;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentRequest;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentResponse;
import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.CurrencyRepository;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.validation.PaymentRequestValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayServiceTest {

  private PaymentsRepository paymentsRepository;
  private PaymentRequestValidator paymentRequestValidator;

  @Mock
  private BankClient bankClient;

  private PaymentGatewayService service;

  @BeforeEach
  void setUp() {
    CurrencyRepository currencyRepository = new CurrencyRepository();

    paymentsRepository = new PaymentsRepository();
    paymentRequestValidator =
        new PaymentRequestValidator(currencyRepository);

    service = new PaymentGatewayService(
        paymentsRepository,
        paymentRequestValidator,
        bankClient
    );
  }

  @Test
  void shouldProcessAuthorizedPayment() {
    PostPaymentRequest request = validPaymentRequest();

    BankPaymentResponse bankResponse = new BankPaymentResponse();
    bankResponse.setAuthorized(true);
    bankResponse.setAuthorizationCode("auth-code");

    when(bankClient.processPayment(any(BankPaymentRequest.class)))
        .thenReturn(bankResponse);

    PaymentResponse result = service.processPayment(request);

    assertNotNull(result.getId());
    assertEquals(PaymentStatus.AUTHORIZED, result.getStatus());
    assertEquals("8877", result.getCardNumberLastFour());
    assertEquals("GBP", result.getCurrency());
    assertEquals(1000L, result.getAmount());

    assertTrue(
        paymentsRepository.get(result.getId()).isPresent()
    );
  }

  @Test
  void shouldProcessDeclinedPayment() {
    PostPaymentRequest request = validPaymentRequest();

    BankPaymentResponse bankResponse = new BankPaymentResponse();
    bankResponse.setAuthorized(false);

    when(bankClient.processPayment(any(BankPaymentRequest.class)))
        .thenReturn(bankResponse);

    PaymentResponse result = service.processPayment(request);

    assertNotNull(result.getId());
    assertEquals(PaymentStatus.DECLINED, result.getStatus());

    assertTrue(
        paymentsRepository.get(result.getId()).isPresent()
    );
  }

  @Test
  void shouldSendCorrectRequestToBank() {
    PostPaymentRequest request = validPaymentRequest();

    BankPaymentResponse bankResponse = new BankPaymentResponse();
    bankResponse.setAuthorized(true);

    when(bankClient.processPayment(any(BankPaymentRequest.class)))
        .thenReturn(bankResponse);

    service.processPayment(request);

    ArgumentCaptor<BankPaymentRequest> captor =
        ArgumentCaptor.forClass(BankPaymentRequest.class);

    verify(bankClient).processPayment(captor.capture());

    BankPaymentRequest bankRequest = captor.getValue();

    assertEquals(
        "2222405343248877",
        bankRequest.getCardNumber()
    );
    assertEquals("12/2030", bankRequest.getExpiryDate());
    assertEquals("GBP", bankRequest.getCurrency());
    assertEquals(1000L, bankRequest.getAmount());
    assertEquals("123", bankRequest.getCvv());
  }

  @Test
  void shouldNotCallBankWhenRequestIsInvalid() {
    PostPaymentRequest request = validPaymentRequest();
    request.setCardNumber("123");

    assertThrows(
        InvalidPaymentRequestException.class,
        () -> service.processPayment(request)
    );

    verifyNoInteractions(bankClient);
  }

  @Test
  void shouldReturnStoredPaymentById() {
    PaymentResponse payment = new PaymentResponse();
    payment.setId(UUID.randomUUID());
    payment.setStatus(PaymentStatus.AUTHORIZED);
    payment.setCardNumberLastFour("8877");
    payment.setExpiryMonth(12);
    payment.setExpiryYear(2030);
    payment.setCurrency("GBP");
    payment.setAmount(1000L);

    paymentsRepository.add(payment);

    PaymentResponse result =
        service.getPaymentById(payment.getId());

    assertSame(payment, result);
  }

  @Test
  void shouldThrowWhenPaymentDoesNotExist() {
    UUID id = UUID.randomUUID();

    assertThrows(
        PaymentNotFoundException.class,
        () -> service.getPaymentById(id)
    );
  }

  private PostPaymentRequest validPaymentRequest() {
    PostPaymentRequest request = new PostPaymentRequest();

    request.setCardNumber("2222405343248877");
    request.setExpiryMonth(12);
    request.setExpiryYear(2030);
    request.setCurrency("gbp");
    request.setAmount(1000L);
    request.setCvv("123");

    return request;
  }
}