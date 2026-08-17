package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentsRepositoryTest {
  private PaymentsRepository paymentsRepository;

  @BeforeEach
  void setUp() {
    paymentsRepository = new PaymentsRepository();
  }

  @Test
  void shouldAddAndRetrievePayment() {
    PaymentResponse payment = new PaymentResponse();
    payment.setId(UUID.randomUUID());
    payment.setStatus(PaymentStatus.AUTHORIZED);
    payment.setCardNumberLastFour("4321");
    payment.setExpiryMonth(12);
    payment.setExpiryYear(2030);
    payment.setCurrency("USD");
    payment.setAmount(1000L);

    paymentsRepository.add(payment);

    Optional<PaymentResponse> result =
        paymentsRepository.get(payment.getId());

    assertTrue(result.isPresent());
    assertSame(payment, result.get());
  }

  @Test
  void shouldReturnEmptyWhenPaymentDoesNotExist() {
    Optional<PaymentResponse> result =
        paymentsRepository.get(UUID.randomUUID());

    assertTrue(result.isEmpty());
  }

}