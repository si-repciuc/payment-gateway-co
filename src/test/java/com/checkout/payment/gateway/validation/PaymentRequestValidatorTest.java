package com.checkout.payment.gateway.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.Currency;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.CurrencyRepository;
import java.time.YearMonth;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentRequestValidatorTest {

  @Mock
  private CurrencyRepository currencyRepository;

  @InjectMocks
  private PaymentRequestValidator validator;

  @Test
  void shouldAcceptValidPaymentRequest() {
    PostPaymentRequest request = validRequest();
    mockSupportedCurrency();

    assertDoesNotThrow(() -> validator.validate(request));
  }

  @Test
  void shouldRejectCardNumberThatIsTooShort() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("1234");

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectCardNumberThatIsTooLong() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("12345678901234567890");

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectNonNumericCardNumber() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("222240534324ABC7");

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectExpiredCard() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(1);
    request.setExpiryYear(2020);

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectExpiryMonthOutsideValidRange() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(13);

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldAcceptCardExpiringInCurrentMonth() {
    PostPaymentRequest request = validRequest();
    YearMonth current = YearMonth.now();
    request.setExpiryMonth(current.getMonthValue());
    request.setExpiryYear(current.getYear());
    mockSupportedCurrency();

    assertDoesNotThrow(() -> validator.validate(request));
  }

  @Test
  void shouldRejectUnsupportedCurrency() {
    PostPaymentRequest request = validRequest();

    when(currencyRepository.findByCode("GBP")).thenReturn(Optional.empty());

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectDisabledCurrency() {
    PostPaymentRequest request = validRequest();

    when(currencyRepository.findByCode("GBP"))
        .thenReturn(Optional.of(new Currency("GBP", "Pound Sterling", false)));

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldAcceptFourDigitCvv() {
    PostPaymentRequest request = validRequest();
    request.setCvv("1234");
    mockSupportedCurrency();

    assertDoesNotThrow(() -> validator.validate(request));
  }

  @Test
  void shouldRejectInvalidCvvLength() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12");
    mockSupportedCurrency();

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectNonNumericCvv() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12A");
    mockSupportedCurrency();

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectZeroAmount() {
    PostPaymentRequest request = validRequest();
    request.setAmount(0L);
    mockSupportedCurrency();

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  @Test
  void shouldRejectNegativeAmount() {
    PostPaymentRequest request = validRequest();
    request.setAmount(-1L);
    mockSupportedCurrency();

    assertThrows(InvalidPaymentRequestException.class, () -> validator.validate(request));
  }

  private void mockSupportedCurrency() {
    when(currencyRepository.findByCode("GBP"))
        .thenReturn(Optional.of(new Currency("GBP", "Pound Sterling", true)));
  }

  private PostPaymentRequest validRequest() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber("2222405343248877");
    request.setExpiryMonth(12);
    request.setExpiryYear(2030);
    request.setCurrency("GBP");
    request.setAmount(1000L);
    request.setCvv("123");
    return request;
  }
}
