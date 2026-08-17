package com.checkout.payment.gateway;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayIntegrationTest {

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

  @DynamicPropertySource
  static void bankProperties(DynamicPropertyRegistry registry) {
    registry.add(
        "bank.base-url",
        () -> "http://"
            + mountebank.getHost()
            + ":"
            + mountebank.getMappedPort(BANK_PORT)
    );

    registry.add(
        "bank.payments-path",
        () -> "/payments"
    );
  }

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void shouldProcessAndRetrievePayment() throws Exception {
    PostPaymentRequest request = createValidPaymentRequest();

    MvcResult postResult =
        mvc.perform(MockMvcRequestBuilders.post("/payment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.status").value("Authorized"))
            .andExpect(jsonPath("$.cardNumberLastFour").value("8877"))
            .andExpect(jsonPath("$.currency").value("GBP"))
            .andExpect(jsonPath("$.amount").value(1000))
            .andReturn();

    JsonNode postResponse =
        objectMapper.readTree(
            postResult.getResponse().getContentAsString()
        );

    String paymentId =
        postResponse.get("id").asText();

    mvc.perform(MockMvcRequestBuilders.get(
            "/payment/" + paymentId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(paymentId))
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.cardNumberLastFour").value("8877"))
        .andExpect(jsonPath("$.expiryMonth").value(12))
        .andExpect(jsonPath("$.expiryYear").value(2030))
        .andExpect(jsonPath("$.currency").value("GBP"))
        .andExpect(jsonPath("$.amount").value(1000));
  }

  private PostPaymentRequest createValidPaymentRequest() {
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