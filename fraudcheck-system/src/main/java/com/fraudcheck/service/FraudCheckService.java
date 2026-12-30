package com.fraudcheck.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fraudcheck.dto.FraudCheckRequest;
import com.fraudcheck.dto.FraudCheckResponse;
import com.fraudcheck.util.AuditLogger;
import com.fraudcheck.util.FraudCheckStatus;
import com.fraudcheck.util.PaymentStatus;

@Service
public class FraudCheckService {

	@Autowired
	private AuditLogger auditLogger;

	private final List<String> blacklistedNames = List.of("Mark Imaginary", "Govind Real", "Shakil Maybe",
			"Chang Imagine");
	private final List<String> blacklistedCountries = List.of("CUB", "IRQ", "IRN", "PRK", "SDN", "SYR");
	private final List<String> blacklistedBanks = List.of("BANK OF KUNLUN", "KARAMAY CITY COMMERCIAL BANK");
	private final List<String> blacklistedInstructions = List.of("Artillery Procurement", "Lethal Chemicals payment");

	public FraudCheckResponse checkFraud(FraudCheckRequest request) {
		String transactionId = request.getTransactionId();

		if (blacklistedNames.contains(request.getPayerName()) || blacklistedNames.contains(request.getPayeeName())) {

			String reason = "payer or payee name in the blacklist";
			
			String fraudCheckStatus = FraudCheckStatus.REJECTED.toString();

			Map<String, Object> details = generateDetails(request, reason, fraudCheckStatus);

			auditLogger.log("FRAUD_CHECK", PaymentStatus.INPROGRESS, "system", "frauckcheck-system",
					request.getTransactionId(), details);

			return new FraudCheckResponse(transactionId, true, reason);
		}

		if (blacklistedCountries.contains(request.getPayerCountryCode())
				|| blacklistedCountries.contains(request.getPayeeCountryCode())) {

			String reason = "payer or payee country in the blacklist";

			String fraudCheckStatus = FraudCheckStatus.REJECTED.toString();

			Map<String, Object> details = generateDetails(request, reason, fraudCheckStatus);

			auditLogger.log("FRAUD_CHECK", PaymentStatus.INPROGRESS, "system", "frauckcheck-system",
					request.getTransactionId(), details);
			
			return new FraudCheckResponse(transactionId, true, reason);
		}

		if (blacklistedBanks.contains(request.getPayerBank().toUpperCase())
				|| blacklistedBanks.contains(request.getPayeeBank().toUpperCase())) {

			String reason = "payer or payee bank in the blacklist";

			String fraudCheckStatus = FraudCheckStatus.REJECTED.toString();

			Map<String, Object> details = generateDetails(request, reason, fraudCheckStatus);

			auditLogger.log("FRAUD_CHECK", PaymentStatus.INPROGRESS, "system", "frauckcheck-system",
					request.getTransactionId(), details);

			return new FraudCheckResponse(transactionId, true, reason);
		}

		if (blacklistedInstructions.contains(request.getPaymentInstruction())) {

			String reason = "payment instruction in the blacklist";

			String fraudCheckStatus = FraudCheckStatus.REJECTED.toString();

			Map<String, Object> details = generateDetails(request, reason, fraudCheckStatus);

			auditLogger.log("FRAUD_CHECK", PaymentStatus.INPROGRESS, "system", "frauckcheck-system",
					request.getTransactionId(), details);

			return new FraudCheckResponse(transactionId, true, reason);
		}

		String reason = "Nothing found, all okay";

		String fraudCheckStatus = FraudCheckStatus.APPROVED.toString();

		Map<String, Object> details = generateDetails(request, reason, fraudCheckStatus);

		auditLogger.log("FRAUD_CHECK", PaymentStatus.INPROGRESS, "system", "frauckcheck-system",
				request.getTransactionId(), details);

		return new FraudCheckResponse(transactionId, false, reason);
	}
	

	private Map<String, Object> generateDetails(FraudCheckRequest request, String reason, String fraudCheckStatus) {
		Map<String, Object> details = new LinkedHashMap<>();
		details.put("fraudCheck", fraudCheckStatus);
		details.put("reason", reason);
		details.put("amount", request.getAmount());
		details.put("currency", request.getCurrency());
		return details;
	}
}