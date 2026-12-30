package com.payment.validator;

import com.payment.dto.PaymentRequestDto;
import com.payment.service.PaymentStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class UUIDValidator implements PaymentValidator {

	private final PaymentStorageService paymentStorageService;

	@Autowired
	public UUIDValidator(PaymentStorageService paymentStorageService) {
		this.paymentStorageService = paymentStorageService;
	}

	@Override
	public String validate(PaymentRequestDto payment) {
		String transactionId = payment.getTransactionId();

		// Regex-based UUID format check
		if (!isValidUUIDFormat(transactionId)) {
			return "Invalid UUID format (regex): " + transactionId;
		}

		boolean exists = paymentStorageService.exists(transactionId.toString());
		//System.out.println("UUID exists in Redis? " + exists);

		if (exists) {
			return "Duplicate transaction ID: " + transactionId;
		}

		return null; // Valid
	}

	// UUID regex pattern
	private static final Pattern UUID_REGEX = Pattern
			.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$");

	private boolean isValidUUIDFormat(String uuid) {
		return uuid != null && UUID_REGEX.matcher(uuid).matches();
	}
}
