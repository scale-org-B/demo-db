package com.payment.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.payment.util.FraudCheckStatus;
import com.payment.util.PaymentStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentModel {

    @NotBlank
    private String transactionId;

    @NotBlank
    private String payerName;

    @NotBlank
    private String payerBank;

    @NotBlank
    @Size(min = 2, max = 3, message = "Country code must be 2 letters (ISO 3166-1 alpha-2)")
    private String payerCountryCode;

    @NotBlank
    private String payerAccount;

    @NotBlank
    private String payeeName;

    @NotBlank
    private String payeeBank;

    @NotBlank
    @Size(min = 2, max = 2, message = "Country code must be 2 letters (ISO 3166-1 alpha-2)")
    private String payeeCountryCode;

    @NotBlank
    private String payeeAccount;

    @NotBlank
    private String paymentInstruction;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String executionDate;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    private String currency;

    @NotNull
    private PaymentStatus paymentStatus;
    
    @NotNull
    private FraudCheckStatus fraudCheck;
    
    private String reason;
    
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private String creationTimestamp;

}
