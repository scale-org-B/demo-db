package com.fraudcheck.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "FraudCheckRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class FraudCheckRequest {

	@XmlElement
    private String transactionId;
	
	@XmlElement
    private String payerName;
	
	@XmlElement
    private String payerBank;
	
	@XmlElement
    private String payerCountryCode;
	
	@XmlElement
    private String payerAccount;
	
	@XmlElement
    private String payeeName;
	
	@XmlElement
    private String payeeBank;
	
	@XmlElement
    private String payeeCountryCode;
	
	@XmlElement
    private String payeeAccount;
	
	@XmlElement
    private String paymentInstruction;
	
	@XmlElement
    private String executionDate;
	
	@XmlElement
    private double amount;
	
	@XmlElement
    private String currency;
	
	@XmlElement
    private String creationTimestamp;

    // Getters and setters omitted for brevity
}