package com.broker.service.model;

import java.math.BigDecimal;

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
    public String executionDate;
    //public LocalDate executionDate;
        
    @XmlElement
    public BigDecimal amount;
    
    @XmlElement
    public String currency;
    
    @XmlElement
    public String creationTimestamp;
    //public ZonedDateTime creationTimestamp;
        
}

