package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.Currency;
import org.springframework.stereotype.Repository;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Repository
public class CurrencyRepository {
  private final Map<String, Currency> currencies = Map.of(
      "GBP", new Currency("GBP", "Pound Sterling", true),
      "USD", new Currency("USD", "US Dollar", true),
      "EUR", new Currency("EUR", "Euro", true)
  );

  public Optional<Currency> findByCode(String code) {
    if (code == null) {
      return Optional.empty();
    }

    return Optional.ofNullable(
        currencies.get(code.toUpperCase(Locale.ROOT))
    );
  }
}
