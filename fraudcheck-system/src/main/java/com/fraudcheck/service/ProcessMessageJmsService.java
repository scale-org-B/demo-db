package com.fraudcheck.service;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import com.fraudcheck.dto.FraudCheckRequest;
import com.fraudcheck.dto.FraudCheckResponse;
import com.fraudcheck.util.AuditLogger;
import com.fraudcheck.util.PaymentStatus;

import jakarta.jms.BytesMessage;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

@Service
public class ProcessMessageJmsService {
	
	@Autowired
	private AuditLogger auditLogger;
	
	@Autowired
	private FraudCheckService fraudCheckService;
	
	@Autowired
	private JmsTemplate jmsTemplate;

	public void process(Message message) throws JMSException {
		
		// Extract transactionId from message header
        //String transactionId = message.getStringProperty("transactionId");
        String transactionId = "fixedValue";
        
		
		try {

			System.out.println("Received JMS message of type: " + message.getClass().getName());
							
			String xmlString = null;

			if (message instanceof TextMessage) {
				xmlString = ((TextMessage) message).getText();
			} else if (message instanceof BytesMessage) {
				BytesMessage bytesMessage = (BytesMessage) message;
				byte[] data = new byte[(int) bytesMessage.getBodyLength()];
				bytesMessage.readBytes(data);
				xmlString = new String(data);
			}

			if (xmlString != null) {

				System.out.println("Received TextMessage:\n" + xmlString);

				try {
					JAXBContext context = JAXBContext.newInstance(FraudCheckRequest.class);
					Unmarshaller unmarshaller = context.createUnmarshaller();
					FraudCheckRequest request = (FraudCheckRequest) unmarshaller
							.unmarshal(new StringReader(xmlString));

					FraudCheckResponse response = fraudCheckService.checkFraud(request);

					JAXBContext responseContext = JAXBContext.newInstance(FraudCheckResponse.class);
					Marshaller marshaller = responseContext.createMarshaller();
					marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

					StringWriter writer = new StringWriter();
					marshaller.marshal(response, writer);
					String responseXml = writer.toString();

					jmsTemplate.convertAndSend("fcs.out.jms", responseXml);

					System.out.println("Message sent to broker:\n" + responseXml);

				} catch (Exception e) {
					
					System.out.println("Failed to parse JSON: " + e.getMessage());
					
					auditLogger.log("FRAUD_CHECK", PaymentStatus.ERROR, "system", "fraudcheck-system", transactionId,
							Map.of("error", e.getMessage()));
				}
			} else {
				
				String errormsg = "Unhandled message type or empty body.";
				
				System.out.println(errormsg);
				
				auditLogger.log("FRAUD_CHECK", PaymentStatus.ERROR, "system", "fraudcheck-system", transactionId,
						Map.of("error", errormsg));
				
			}

		} catch (JMSException e) {
			
			auditLogger.log("FRAUD_CHECK", PaymentStatus.ERROR, "system", "fraudcheck-system", transactionId,
					Map.of("error", e.getMessage()));
			
			e.printStackTrace();
		}
	}
}
