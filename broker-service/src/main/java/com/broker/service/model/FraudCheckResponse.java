package com.broker.service.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "FraudCheckResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class FraudCheckResponse {
	
	@XmlElement
	private String transactionId;
	
	@XmlElement
    private boolean isFraud;
	
	@XmlElement
    private String reason;
}
