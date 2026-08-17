package com.checkout.payment.gateway.integration.bank;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.checkout.payment.gateway.exception.BankUnavailableException;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentRequest;
import com.checkout.payment.gateway.integration.bank.model.BankPaymentResponse;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

@Testcontainers
class BankClientIntegrationTest {

  private static final int BANK_PORT = 8080;

  @Container
  static final GenericContainer<?> mountebank =
      new GenericContainer<>(
          DockerImageName.parse("bbyars/mountebank:2.8.1")
      )
          .withExposedPorts(BANK_PORT)
          .withCopyFileToContainer(
              MountableFile.forHostPath("imposters"),
              "/imposters"
          )
          .withCommand(
              "--configfile",
              "/imposters/bank_simulator.ejs",
              "--allowInjection"
          );

  private BankClient bankClient;

  @BeforeEach
  void setUp() {
    String bankBaseUrl =
        "http://"
            + mountebank.getHost()
            + ":"
            + mountebank.getMappedPort(BANK_PORT);

    var restTemplate =
        new RestTemplateBuilder()
            .setConnectTimeout(Duration.ofSeconds(10))
            .setReadTimeout(Duration.ofSeconds(10))
            .build();

    bankClient =
        new BankClient(
            restTemplate,
            bankBaseUrl,
            "/payments"
        );
  }

  @Test
  void shouldReturnAuthorizedWhenCardNumberEndsInOddDigit() {
    BankPaymentRequest request =
        createPaymentRequest("2222405343248877");

    BankPaymentResponse response =
        bankClient.processPayment(request);

    assertTrue(response.isAuthorized());
    assertNotNull(response.getAuthorizationCode());
  }

  @Test
  void shouldReturnDeclinedWhenCardNumberEndsInEvenDigit() {
    BankPaymentRequest request =
        createPaymentRequest("2222405343248876");

    BankPaymentResponse response =
        bankClient.processPayment(request);

    assertFalse(response.isAuthorized());
  }

  @Test
  void shouldThrowBankUnavailableWhenCardNumberEndsInZero() {
    BankPaymentRequest request =
        createPaymentRequest("2222405343248870");

    assertThrows(
        BankUnavailableException.class,
        () -> bankClient.processPayment(request)
    );
  }

  private BankPaymentRequest createPaymentRequest(String cardNumber) {
    BankPaymentRequest request = new BankPaymentRequest();

    request.setCardNumber(cardNumber);
    request.setExpiryDate("12/2030");
    request.setCurrency("GBP");
    request.setAmount(1000L);
    request.setCvv("123");

    return request;
  }
}
