package com.fraudcheck.listener;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.fraudcheck.service.ProcessMessageJmsService;
import com.fraudcheck.service.ProcessMessageRestService;

import ch.qos.logback.classic.Logger;
import jakarta.jms.Message;

@Component
public class FraudCheckListener {

	@Autowired
	ProcessMessageJmsService processMessageJms;
	@Autowired
	ProcessMessageRestService processMessageRest;
	

	@JmsListener(destination = "fcs.in.jms")
	public void receiveMessageJms(Message message) throws Exception {

		// Create a Logger instance
		Logger log = (Logger) LoggerFactory.getLogger(FraudCheckListener.class);
		log.info("FraudCheckListener Service started");
		
		processMessageJms.process(message);

	}
	
	
	@JmsListener(destination = "fcs.in.rest")
	public void receiveMessageRest(Message message) throws Exception {

		// Create a Logger instance
		Logger log = (Logger) LoggerFactory.getLogger(FraudCheckListener.class);
		log.info("FraudCheckListener Service started");
		
		processMessageRest.process(message);

	}
}