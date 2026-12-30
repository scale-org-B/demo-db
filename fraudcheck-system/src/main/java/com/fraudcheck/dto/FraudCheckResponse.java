package com.fraudcheck.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "FraudCheckResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class FraudCheckResponse {

    private String transactionId;
    private boolean isFraud;
    private String reason;

    public FraudCheckResponse() {}

    public FraudCheckResponse(String transactionId, boolean isFraud, String reason) {
        this.transactionId = transactionId;
        this.isFraud = isFraud;
        this.reason = reason;
    }

    // Getters and setters omitted for brevity
}