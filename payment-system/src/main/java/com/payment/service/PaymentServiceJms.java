// PaymentService.java
package com.payment.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.consprod.ProdPpsOutRequestJms;
import com.payment.dto.PaymentRequestDto;
import com.payment.model.PaymentModel;
import com.payment.util.AuditLogger;
import com.payment.util.FraudCheckStatus;
import com.payment.util.PaymentStatus;
import com.payment.validator.IsoCountryValidator;
import com.payment.validator.IsoCurrencyValidator;
import com.payment.validator.PaymentValidator;
import com.payment.validator.UUIDValidator;
import com.payment.validator.ValidationResult;

import ch.qos.logback.classic.Logger;

@Service
public class PaymentServiceJms {

    private final AuditLogger auditLogger;
    private final List<PaymentValidator> validators;

    @Autowired
    public PaymentServiceJms(AuditLogger auditLogger, List<PaymentValidator> validators) {
        this.auditLogger = auditLogger;
        this.validators = validators;

    }

    public ValidationResult validate(PaymentRequestDto payment) {
        ValidationResult result = new ValidationResult();

        for (PaymentValidator validator : validators) {
            String error = validator.validate(payment);
            if (error != null) {
                result.addError(error);
            }
        }

        return result;
    }

	@Async("taskExecutor")
	public void processRequest(PaymentRequestDto payment, PaymentStorageService paymentStore) {

		Logger log = (Logger) LoggerFactory.getLogger(PaymentServiceJms.class);

		ProdPpsOutRequestJms sendRequest = new ProdPpsOutRequestJms();

		try {
			
			String result = sendRequest.sendPpsOutRequest(payment); // sync call
			System.out.println("✅ Response: " + result);

			ObjectMapper mapper = new ObjectMapper();
			JsonNode jsonNode = mapper.readTree(result);
			String transactionId = jsonNode.get("transactionId").asText();

			if (jsonNode.has("transactionId")) {
				
				boolean updated = paymentStore.updateStatusById(transactionId, PaymentStatus.INPROGRESS);

				auditLogger.log("PROCESS_PAYMENT", updated ? PaymentStatus.INPROGRESS : PaymentStatus.FAILED,
						"api-client", "payment-system",  transactionId,
						Map.of("amount", payment.getAmount(), "currency", payment.getCurrency()));
				System.out.println("📌 Status updated: " + updated);

			} else {
				System.err.println("⚠️ 'transactionId' not found in response");

				log.error("Error processing payment response for transactionId {}: {}", transactionId);

				paymentStore.updateStatusById(transactionId, PaymentStatus.ERROR);

				auditLogger.log("PROCESS_PAYMENT", PaymentStatus.ERROR, "api-client", "payment-system", transactionId,
						Map.of("error", "⚠️ 'transactionId' not found in response"));
			}

		} catch (Exception e) {
			System.err.println("❌ Failed to send or process message: " + e.getMessage());
			e.printStackTrace();

			String transactionId = payment.getTransactionId();
			String errorTransactionId = (transactionId != null) ? transactionId : "transactionId NOT FOUND";

			log.error("Error processing payment response for transactionId {}: {}", errorTransactionId, e.getMessage(),
					e);

			paymentStore.updateStatusById(errorTransactionId, PaymentStatus.ERROR);

			auditLogger.log("PROCESS_PAYMENT", PaymentStatus.ERROR, "api-client", "payment-system", errorTransactionId,
					Map.of("error", e.getMessage()));

		}
	}

	@Async("taskExecutor")
	public void processResponse(PaymentStorageService paymentStore, String transactionId, FraudCheckStatus fraudCheck,
			String reason) {

		Logger log = (Logger) LoggerFactory.getLogger(PaymentServiceJms.class);

		PaymentModel payment = null; // declared outside for catch block

		try {

			Optional<PaymentModel> optionalPayment = paymentStore.getById(transactionId);

			if (optionalPayment.isEmpty()) {

				String error = String.format("Payment with ID [%s] not found. Skipping processing.", transactionId);

				log.warn(error);

				auditLogger.log("PROCESS_PAYMENT", PaymentStatus.ERROR, "api-client", "payment-system", transactionId,
						Map.of("error", error));

				return;
			}

			payment = optionalPayment.get();

			if (fraudCheck == FraudCheckStatus.APPROVED) {

				// TODO: put your actual payment processing logic here
				log.info("########## PAYMENT COMPLETED!!! Payment processed: {}", payment + " #########");
				// e.g., send to downstream systems, trigger settlement, etc.

				paymentStore.updateStatusById(transactionId, PaymentStatus.COMPLETED);
				paymentStore.updateFraudCheckById(transactionId, fraudCheck, reason);

				
				auditLogger.log("PROCESS_PAYMENT", PaymentStatus.COMPLETED, "api-client", "payment-system",
						payment.getTransactionId(), Map.of("amount", payment.getAmount(), "currency",
								payment.getCurrency(), "fraudCheck", fraudCheck.toString(), "reason", reason));

			} else {
				log.info("Payment is NOT approved. Updating status only: {} - Reason: {}", fraudCheck, reason);
				
				paymentStore.updateStatusById(transactionId, PaymentStatus.FAILED);
				paymentStore.updateFraudCheckById(transactionId, fraudCheck, reason);				

				auditLogger.log("PROCESS_PAYMENT", PaymentStatus.FAILED, "api-client", "payment-system",
						payment.getTransactionId(), Map.of("amount", payment.getAmount(), "currency",
								payment.getCurrency(), "fraudCheck", fraudCheck.toString(), "reason", reason));
			}

		} catch (Exception e) {

			String errorTransactionId = (transactionId != null) ? transactionId : "transactionId NOT FOUND";

			log.error("Error processing payment response for transactionId {}: {}", errorTransactionId, e.getMessage(),
					e);

			auditLogger.log("PROCESS_PAYMENT", PaymentStatus.ERROR, "api-client", "payment-system", errorTransactionId,
					Map.of("error", e.getMessage()));
			// optionally: you might want to update status to FAILED or store error info

			System.out.println("Payment Error: " + errorTransactionId);

		}
	}
}
