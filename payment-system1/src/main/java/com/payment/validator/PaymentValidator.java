package com.payment.validator;

import com.payment.dto.PaymentRequestDto;

public interface PaymentValidator {
    /**
     * @param payment the payment to validate
     * @return null if valid; otherwise, a specific error message
     */
    String validate(PaymentRequestDto payment);
}
