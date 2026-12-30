package com.payment.validator;

import java.util.Locale;

import org.springframework.stereotype.Component;

import com.payment.dto.PaymentRequestDto;

@Component
public class IsoCountryValidator implements PaymentValidator {

    @Override
    public String validate(PaymentRequestDto payment) {
        String payerCode = payment.getPayerCountryCode();
        String payeeCode = payment.getPayeeCountryCode();

        boolean payerValid = isValidISO3Country(payerCode);
        boolean payeeValid = isValidISO3Country(payeeCode);

        if (!payerValid && !payeeValid) {
            return "Invalid payer and payee country codes: " + payerCode + ", " + payeeCode;
        } else if (!payerValid) {
            return "Invalid payer country code: " + payerCode;
        } else if (!payeeValid) {
            return "Invalid payee country code: " + payeeCode;
        }

        return null; // Valid
    }

    private boolean isValidISO3Country(String code) {
        for (String country : Locale.getISOCountries()) {
            Locale locale = new Locale("", country);
            if (locale.getISO3Country().equalsIgnoreCase(code)) {
                return true;
            }
        }
        return false;
    }
}
