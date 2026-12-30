package com.payment.validator;

import java.util.Currency;

import org.springframework.stereotype.Component;

import com.payment.dto.PaymentRequestDto;

@Component
public class IsoCurrencyValidator implements PaymentValidator {

    @Override
    public String validate(PaymentRequestDto payment) {
        String currency = payment.getCurrency();

        try {
            Currency.getInstance(currency);
            return null; // Valid
        } catch (IllegalArgumentException e) {
            return "Invalid ISO currency code: " + currency;
        }
    }
}
