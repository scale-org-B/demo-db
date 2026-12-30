package com.payment.controller;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.payment.dto.CreatePaymentResponseDto;
import com.payment.dto.PaginatedResponsedDto;
import com.payment.dto.PaymentRequestDto;
import com.payment.dto.PaymentResponseDto;
import com.payment.model.PaymentModel;
import com.payment.service.PaymentServiceRest;
import com.payment.service.PaymentStorageService;
import com.payment.util.AuditLogger;
import com.payment.util.PaymentStatus;
import com.payment.validator.ValidationResult;

import ch.qos.logback.classic.Logger;
import jakarta.validation.Valid;
import jakarta.annotation.Generated;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment System1 (Rest)", description = "API for managing payments")
@Generated(value = "com.payment.codegen.PaymentControllerRest")
public class PaymentControllerRestApi {

    @Autowired
    private AuditLogger auditLogger;
    @Autowired
    private final PaymentServiceRest paymentService;
    @Autowired
    private final PaymentStorageService paymentStorageService;

    public PaymentControllerRestApi(PaymentServiceRest paymentService, PaymentStorageService paymentStorageService) {
        this.paymentService = paymentService;
        this.paymentStorageService = paymentStorageService;
    }

    @PostMapping
    @Operation(summary = "Create a payment", description = "Creates and sends a payment via JMS")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Payment created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "500", description = "Payment processing failed")
    })
    public ResponseEntity<?> create(@Valid @RequestBody PaymentRequestDto paymentDto) {
    	
		if (paymentDto.getTransactionId() == null || paymentDto.getTransactionId().isEmpty()) {
			return ResponseEntity.badRequest().body("Invalid payment request - missing transactionId");
		}

		ValidationResult result = paymentService.validate(paymentDto);

		if (!result.isValid()) {
			return ResponseEntity.badRequest().body(result.getErrors()); // return the full list of validation error
																			// messages
		}

        
        // Use provided creationTimestamp or generate one
        String creationTimestamp = (paymentDto.getCreationTimestamp() != null && !paymentDto.getCreationTimestamp().isEmpty())
                ? paymentDto.getCreationTimestamp()
                : Instant.now().toString();

        // Set the timestamp on the DTO for consistency
        paymentDto.setCreationTimestamp(creationTimestamp);

        PaymentModel payment = PaymentModel.builder()
                .transactionId(paymentDto.getTransactionId())
                .payerName(paymentDto.getPayerName())
                .payerBank(paymentDto.getPayerBank())
                .payerCountryCode(paymentDto.getPayerCountryCode())
                .payerAccount(paymentDto.getPayerAccount())
                .payeeName(paymentDto.getPayeeName())
                .payeeBank(paymentDto.getPayeeBank())
                .payeeCountryCode(paymentDto.getPayeeCountryCode())
                .payeeAccount(paymentDto.getPayerAccount()) // Still marked: confirm if this is correct
                .paymentInstruction(paymentDto.getPaymentInstruction())
                .executionDate(paymentDto.getExecutionDate())
                .amount(paymentDto.getAmount())
                .currency(paymentDto.getCurrency())
                .paymentStatus(PaymentStatus.CREATED)
                .creationTimestamp(creationTimestamp)
                .build();

        paymentStorageService.storePayment(payment);

        try {
            paymentService.processRequest(paymentDto, paymentStorageService);

            auditLogger.log("CREATE_PAYMENT", PaymentStatus.CREATED, "api-client", "payment-system",
                    paymentDto.getTransactionId(),
                    Map.of("amount", paymentDto.getAmount(), "currency", paymentDto.getCurrency()));

            CreatePaymentResponseDto response = CreatePaymentResponseDto.builder()
                    .message("Payment created successfully")
                    .transactionId(paymentDto.getTransactionId())
                    .status(PaymentStatus.CREATED.name())
                    .creationTimestamp(creationTimestamp)
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            auditLogger.log("CREATE_PAYMENT", PaymentStatus.NOT_CREATED, "api-client", "payment-system",
                    paymentDto.getTransactionId(), Map.of("error", e.getMessage()));

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Payment processing failed: " + e.getMessage());
        }
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get payment by transaction ID", description = "Retrieves payment information by transaction ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment found"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<PaymentResponseDto> getPaymentByTransactionId(@PathVariable String transactionId) {
        Optional<PaymentModel> paymentOptional = paymentStorageService.getById(transactionId);

        return paymentOptional.map(paymentModel -> ResponseEntity.ok(PaymentResponseDto.builder()
                .transactionId(paymentModel.getTransactionId())
                .paymentInstruction(paymentModel.getPaymentInstruction())
                .executionDate(paymentModel.getExecutionDate())
                .amount(paymentModel.getAmount())
                .currency(paymentModel.getCurrency())
                .paymentStatus(paymentModel.getPaymentStatus())
                .fraudCheck(paymentModel.getFraudCheck())
                .reason(paymentModel.getReason())
                .build()))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(PaymentResponseDto.builder()
                .reason("Payment not found. Please verify the transaction ID and try again.").build()));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all payments", description = "Returns all stored payments")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payments retrieved"),
        @ApiResponse(responseCode = "404", description = "No payments found")
    })
    public ResponseEntity<?> getAll() {
        ConcurrentHashMap<String, PaymentModel> allPayments = paymentStorageService.getAllPayments();

        if (allPayments.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "No payments found."));
        }

        return ResponseEntity.ok(allPayments);
    }

    @DeleteMapping("/{transactionId}")
    @Operation(summary = "Delete a payment", description = "Deletes a payment by transaction ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found"),
        @ApiResponse(responseCode = "500", description = "Error during deletion")
    })
    public ResponseEntity<String> delete(@PathVariable String transactionId) {
        Logger log = (Logger) LoggerFactory.getLogger(PaymentServiceRest.class);

        Optional<PaymentModel> paymentOptional = paymentStorageService.getById(transactionId);
        PaymentModel payment = null;

        if (paymentOptional.isEmpty()) {
            log.warn("Payment with ID {} not found. Skipping processing.", transactionId);
        } else {
            payment = paymentOptional.get();

            try {
                boolean deleted = paymentStorageService.deleteById(transactionId);

                if (deleted) {
                    auditLogger.log("DELETE_PAYMENT", PaymentStatus.DELETED, "api-client", "payment-system1",
                            payment.getTransactionId(),
                            Map.of("amount", payment.getAmount(), "currency", payment.getCurrency()));
                    return ResponseEntity.ok("Deleted successfully");
                } else {
                    auditLogger.log("DELETE_PAYMENT", PaymentStatus.NOT_FOUND, "api-client", "payment-system1",
                            payment.getTransactionId(),
                            Map.of("amount", payment.getAmount(), "currency", payment.getCurrency()));
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found");
                }
            } catch (Exception e) {
                auditLogger.log("DELETE_PAYMENT", PaymentStatus.ERROR, "api-client", "payment-system1",
                        payment.getTransactionId(), Map.of("error", e.getMessage()));

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error occurred during deletion");
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment not found");
    }
    
	@GetMapping("/all-paginated")
	@Operation(summary = "Get paginated payments", description = "Retrieve paginated list of payments from in-memory storage")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Paginated payments returned successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
			@ApiResponse(responseCode = "404", description = "No payments found") })
	@Parameters({ @Parameter(name = "page", description = "Page number (starts at 1)", example = "1"),
			@Parameter(name = "size", description = "Number of items per page", example = "10") })
	public ResponseEntity<?> getAllPaginated(@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {

		ConcurrentHashMap<String, PaymentModel> allPayments = paymentStorageService.getAllPayments();

		if (allPayments.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "No payments found."));
		}

		List<PaymentModel> paymentsList = new ArrayList<>(allPayments.values());

		int fromIndex = (page - 1) * size;
		int toIndex = Math.min(fromIndex + size, paymentsList.size());

		if (fromIndex >= paymentsList.size() || fromIndex < 0) {
			return ResponseEntity.badRequest().body(Map.of("message", "Invalid page index."));
		}

		List<PaymentModel> paginatedList = paymentsList.subList(fromIndex, toIndex);

		PaginatedResponsedDto<PaymentModel> response = new PaginatedResponsedDto<>(page, size, paymentsList.size(),
				paginatedList);

		return ResponseEntity.ok(response);
	}
    
}
