package com.checkout.payment.gateway.validation;

import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.CurrencyRepository;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
public class PaymentRequestValidator {

  private static final int MIN_CARD_NUMBER_LENGTH = 14;
  private static final int MAX_CARD_NUMBER_LENGTH = 19;

  private static final int MIN_CVV_LENGTH = 3;
  private static final int MAX_CVV_LENGTH = 4;

  private static final int MIN_EXPIRY_MONTH = 1;
  private static final int MAX_EXPIRY_MONTH = 12;

  private final CurrencyRepository currencyRepository;

  public PaymentRequestValidator(
      CurrencyRepository currencyRepository) {
    this.currencyRepository = currencyRepository;
  }

  public void validate(PostPaymentRequest request) {
    validateCardNumber(request.getCardNumber());
    validateExpiry(request.getExpiryMonth(), request.getExpiryYear());
    validateCurrency(request.getCurrency());
    validateAmount(request.getAmount());
    validateCvv(request.getCvv());
  }

  private void validateCardNumber(String cardNumber) {
    if (cardNumber == null
        || cardNumber.length() < MIN_CARD_NUMBER_LENGTH
        || cardNumber.length() > MAX_CARD_NUMBER_LENGTH
        || !cardNumber.chars().allMatch(Character::isDigit)) {
      throw new InvalidPaymentRequestException("Invalid card number");
    }
  }

  private void validateExpiry(Integer month, Integer year) {
    if (month == null
        || year == null
        || month < MIN_EXPIRY_MONTH
        || month > MAX_EXPIRY_MONTH) {
      throw new InvalidPaymentRequestException("Invalid expiry date");
    }

    YearMonth expiry = YearMonth.of(year, month);
    YearMonth current = YearMonth.now();

    if (expiry.isBefore(current)) {
      throw new InvalidPaymentRequestException("Card has expired");
    }
  }

  private void validateCurrency(String currencyCode) {
    if (currencyCode == null || currencyCode.length() != 3) {
      throw new InvalidPaymentRequestException("Invalid currency");
    }

    currencyRepository.findByCode(currencyCode)
        .filter(currency -> currency.enabled())
        .orElseThrow(() ->
            new InvalidPaymentRequestException("Unsupported currency"));
  }

  private void validateAmount(Long amount) {
    if (amount == null || amount <= 0) {
      throw new InvalidPaymentRequestException("Invalid amount");
    }
  }

  private void validateCvv(String cvv) {
    if (cvv == null
        || cvv.length() < MIN_CVV_LENGTH
        || cvv.length() > MAX_CVV_LENGTH
        || !cvv.chars().allMatch(Character::isDigit)) {
      throw new InvalidPaymentRequestException("Invalid CVV");
    }
  }
}
