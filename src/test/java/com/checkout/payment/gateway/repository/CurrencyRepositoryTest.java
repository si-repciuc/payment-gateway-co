package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.Currency;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyRepositoryTest {

  private final CurrencyRepository repository = new CurrencyRepository();

  @Test
  void shouldFindCurrencyByCode() {
    Optional<Currency> result = repository.findByCode("GBP");

    assertTrue(result.isPresent());
    assertEquals("GBP", result.get().code());
    assertEquals("Pound Sterling", result.get().name());
    assertTrue(result.get().enabled());
  }

  @Test
  void shouldFindCurrencyIgnoringCase() {
    Optional<Currency> result = repository.findByCode("gbp");

    assertTrue(result.isPresent());
    assertEquals("GBP", result.get().code());
  }

  @Test
  void shouldReturnEmptyForUnsupportedCurrency() {
    Optional<Currency> result = repository.findByCode("RON");

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldReturnEmptyForNullCurrencyCode() {
    assertTrue(repository.findByCode(null).isEmpty());
  }
}
