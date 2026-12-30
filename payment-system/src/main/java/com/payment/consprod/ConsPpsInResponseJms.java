package com.payment.consprod;

import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.service.PaymentServiceJms;
import com.payment.service.PaymentStorageService;
import com.payment.util.FraudCheckStatus;

import ch.qos.logback.classic.Logger;
import jakarta.jms.BytesMessage;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;

@Component
public class ConsPpsInResponseJms {
	

	private final PaymentServiceJms paymentService;

	private final PaymentStorageService paymentStorageService;

	// Constructor injection (recommended)
	public ConsPpsInResponseJms(PaymentStorageService paymentStorageService, PaymentServiceJms paymentService) {
		this.paymentStorageService = paymentStorageService;
		this.paymentService = paymentService;

	}

	@JmsListener(destination = "pps.in.jms")
	public void receiveMessage(Message message) throws JMSException {
		
	   	// Create a Logger instance
	    Logger log = (Logger) LoggerFactory.getLogger(ConsPpsInResponseJms.class);
		log.info("GetPpsInResponseJms Service started");

		try {

			ObjectMapper objectMapper = new ObjectMapper();

			if (message != null) {
				System.out.println("Received JMS message of type: " + message.getClass().getName());

				String jsonString = null;

				if (message instanceof TextMessage) {
					jsonString = ((TextMessage) message).getText();
				} else if (message instanceof BytesMessage) {
					BytesMessage bytesMessage = (BytesMessage) message;
					byte[] data = new byte[(int) bytesMessage.getBodyLength()];
					bytesMessage.readBytes(data);
					jsonString = new String(data);
				}

				if (jsonString != null) {
					System.out.println("Raw JSON: " + jsonString);
					try {
						JsonNode jsonNode = objectMapper.readTree(jsonString);

						String transactionId = jsonNode.get("transactionId").asText();
						boolean fraud = jsonNode.get("fraud").asBoolean();
						String reason = jsonNode.get("reason").asText();

						FraudCheckStatus fraudCheck = fraud ? FraudCheckStatus.REJECTED : FraudCheckStatus.APPROVED;

						//boolean updated = paymentStorageService.updateStatusAndReasonById(transactionId, status, reason);
						
		                paymentService.processResponse(paymentStorageService, transactionId, fraudCheck, reason);

					} catch (Exception e) {
						System.out.println("Failed to parse JSON: " + e.getMessage());
					}
				} else {
					System.out.println("Unhandled message type or empty body.");
				}
			} else {
				System.out.println("No message received.");
			}

		} catch (JMSException e) {
			e.printStackTrace();
		}
	}
}
