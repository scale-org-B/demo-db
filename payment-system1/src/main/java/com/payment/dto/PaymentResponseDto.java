package com.payment.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.util.FraudCheckStatus;
import com.payment.util.PaymentStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentResponseDto {
	
    private String transactionId;
    private String paymentInstruction;
    private String executionDate;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus paymentStatus;
    private FraudCheckStatus fraudCheck;
    private String reason;

    
//	public String getTransactionId() {
//		return transactionId;
//	}
//	public void setTransactionId(String transactionId) {
//		this.transactionId = transactionId;
//	}
//	public String getPaymentInstruction() {
//		return paymentInstruction;
//	}
//	public void setPaymentInstruction(String paymentInstruction) {
//		this.paymentInstruction = paymentInstruction;
//	}
//	public String getExecutionDate() {
//		return executionDate;
//	}
//	public void setExecutionDate(String executionDate) {
//		this.executionDate = executionDate;
//	}
//	public BigDecimal getAmount() {
//		return amount;
//	}
//	public void setAmount(BigDecimal amount) {
//		this.amount = amount;
//	}
//	public String getCurrency() {
//		return currency;
//	}
//	public void setCurrency(String currency) {
//		this.currency = currency;
//	}
//	public String getCreationTimestamp() {
//		return creationTimestamp;
//	}
//	public void setCreationTimestamp(String creationTimestamp) {
//		this.creationTimestamp = creationTimestamp;
//	}
//	public PaymentStatus getStatus() {
//		return paymentStatus;
//	}
//	public void setStatus(PaymentStatus status) {
//		this.paymentStatus = status;
//	}  
//	
//	public void setReason(String reason) {
//		this.reason = reason;
//	}
//	public String getReason() {
//		return reason;
//	}

 }
