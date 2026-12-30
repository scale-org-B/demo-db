package com.broker.service.router;

import java.util.Map;

import org.apache.camel.Exchange;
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
public class RouterServiceRest extends RouteBuilder {
	
	// Create a Logger instance
    private static final Logger log = LoggerFactory.getLogger(RouterServiceRest.class);
	
	private final AuditLogger auditLogger;

	@Autowired
	public RouterServiceRest(AuditLogger auditLogger) {
		this.auditLogger = auditLogger;
	}

	@Override
	public void configure() throws Exception {
		
		log.info("RouterServiceRest Service started");
		
		// Create a Logger instance
		Logger log = (Logger) LoggerFactory.getLogger(RouterServiceRest.class);
		log.info("RouterServiceRest Service started");
		
		// REST configuration
		restConfiguration()
			.component("servlet")
			.contextPath("/camel");

		// REST POST endpoint to receive JSON and put on queue
		rest("/pps-out")
			.post()
			.consumes("application/json") //consume the JSON received
			.to("direct:handlePpsOut");

		from("direct:handlePpsOut")
			.to("activemq:queue:pps.out.rest?exchangePattern=InOnly&requestTimeout=60000");
			       
        
		// REST GET endpoint to poll queue and respond JSON 
        rest("/pps-in")
	        .get()
	        .produces("application/json") // produces the JSON responded
	        .to("direct:getPpsIn");

        from("direct:getPpsIn")
	        .pollEnrich("activemq:queue:pps.in.rest", 1000) // waits max 1s for a message
	        .choice()
	            .when(body().isNull())
	                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(204)) // Set HTTP status to 204 No Content
	                .setBody(constant("{\"message\": null}")) // Return a null message in body
	                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
	            .otherwise()
	                .unmarshal().json(JsonLibrary.Jackson, FraudCheckResponse.class)
	                .marshal().json(JsonLibrary.Jackson)
	                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(200)) // Set HTTP status to 200 OK for success
	                .log("Sending response from pps.in.rest: ${body}");

		//Routes originating from Rest
		
		from("activemq:queue:pps.out.rest")
	    .log(">>> Received JSON from PPS: ${body}")
	    .unmarshal().json(JsonLibrary.Jackson, FraudCheckRequest.class) // from JSON to Java
	    .process(exchange -> {
	        FraudCheckRequest req = exchange.getIn().getBody(FraudCheckRequest.class);
	        exchange.getIn().setHeader("transactionId", req.getTransactionId());
	        
			auditLogger.log("MESSAGE_ROUTING", PaymentStatus.INPROGRESS, "system", "payment-system1",
					req.getTransactionId(), Map.of("amount", req.getAmount(), "currency", req.getCurrency()));
	        
	    })
	    .marshal().jaxb("com.broker.service.model") // from Java to XML
	    .log("Routing message with transactionId = ${header.transactionId}")
	    .to("activemq:queue:fcs.in.rest")
	    .routeId("json-to-xml-rest"); // routeId stays static
		

		
		from("activemq:queue:fcs.out.rest")
	    .log(">>> Received XML from FCS: ${body}")
	    .unmarshal().jaxb("com.broker.service.model") // from XML to Java
	    .process(exchange -> {
	        FraudCheckResponse resp = exchange.getIn().getBody(FraudCheckResponse.class);
	        exchange.getIn().setHeader("transactionId", resp.getTransactionId());
	        
			boolean fraudCheck = resp.isFraud();
			String reason = resp.getReason();
			FraudCheckStatus fraudCheckStatus = fraudCheck ? FraudCheckStatus.REJECTED : FraudCheckStatus.APPROVED;
			//PaymentStatus paymentStatus = fraudCheck ? PaymentStatus.FAILED : PaymentStatus.INPROGRESS;

			auditLogger.log("MESSAGE_ROUTING", PaymentStatus.INPROGRESS, "system", "fraudcheck-system",
					resp.getTransactionId(), Map.of("fraudCheck", fraudCheckStatus.toString(), "reason", reason));
	        
	    })
	    .marshal().json(JsonLibrary.Jackson) // from Java to JSON
	    .log("Routing JSON message with transactionId = ${header.transactionId}")
	    .to("activemq:queue:pps.in.rest")
	    .routeId("xml-to-json-rest");
	
	}
}