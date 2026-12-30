package com.broker.service.router;

import java.util.Map;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.broker.service.model.FraudCheckRequest;
import com.broker.service.model.FraudCheckResponse;
import com.broker.service.util.AuditLogger;
import com.broker.service.util.FraudCheckStatus;
import com.broker.service.util.PaymentStatus;


@Component
public class RouterServiceJms extends RouteBuilder {

	// Create a Logger instance
    private static final Logger log = LoggerFactory.getLogger(RouterServiceJms.class);
	
	private final AuditLogger auditLogger;

	@Autowired
	public RouterServiceJms(AuditLogger auditLogger) {
		this.auditLogger = auditLogger;
	}

	@Override
	public void configure() throws Exception {
		
		log.info("RouterServiceJms Service started");


		from("activemq:queue:pps.out.jms").log(">>> Received JSON from PPS: ${body}").unmarshal()
				.json(JsonLibrary.Jackson, FraudCheckRequest.class) // from JSON to Java (raw data ➝ Java object)
				.process(exchange -> {
					FraudCheckRequest req = exchange.getIn().getBody(FraudCheckRequest.class);
					exchange.getIn().setHeader("transactionId", req.getTransactionId());

					auditLogger.log("MESSAGE_ROUTING", PaymentStatus.INPROGRESS, "system", "payment-system",
							req.getTransactionId(), Map.of("amount", req.getAmount(), "currency", req.getCurrency()));
					
				}).marshal().jaxb("com.broker.service.model") // from Java to XML (Java object ➝ raw data)
				.log("Routing message with transactionId = ${header.transactionId}")
				.to("activemq:queue:fcs.in.jms")
				.routeId("json-to-xml-jms");
		

		from("activemq:queue:fcs.out.jms").log(">>> Received XML from FCS: ${body}").unmarshal()
				.jaxb("com.broker.service.model") // from XML to Java (raw data ➝ Java object)
				.process(exchange -> {
					FraudCheckResponse resp = exchange.getIn().getBody(FraudCheckResponse.class);
					exchange.getIn().setHeader("transactionId", resp.getTransactionId());
					
					boolean fraudCheck = resp.isFraud();
					String reason = resp.getReason();
					FraudCheckStatus fraudCheckStatus = fraudCheck ? FraudCheckStatus.REJECTED : FraudCheckStatus.APPROVED;
					
					//PaymentStatus paymentStatus = fraudCheck ? PaymentStatus.FAILED : PaymentStatus.INPROGRESS;

					auditLogger.log("MESSAGE_ROUTING", PaymentStatus.INPROGRESS, "system", "fraudcheck-system",
							resp.getTransactionId(), Map.of("fraudCheck", fraudCheckStatus.toString(), "reason", reason));							
							
					
				}).marshal().json(JsonLibrary.Jackson) // from Java to JSON (Java object ➝ raw data)
				.log("Routing JSON message with transactionId = ${header.transactionId}")
				.to("activemq:queue:pps.in.jms").routeId("xml-to-json-jms");

	}
}