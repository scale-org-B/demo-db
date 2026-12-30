package com.payment.util;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuditLogger {

    private static final Logger auditLog = LoggerFactory.getLogger("AUDIT");
    
    //private static final Logger log = LoggerFactory.getLogger(AuditLogger.class); // <- use default class-based logger


    private final JmsTemplate jmsTemplate;

    public AuditLogger(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void log(String action, PaymentStatus paymentStatus, String user, String service, String correlationId, Map<String, Object> details) {
        try {
            // Add MDC for structured logging
            MDC.put("action", action);
            MDC.put("paymentStatus", paymentStatus.toString());
            MDC.put("user", user);
            MDC.put("service", service);
            MDC.put("correlationId", correlationId);
            MDC.put("details", details.toString());

            // Log to stdout for OpenShift (Fluent Bit / container logs)
            auditLog.info("AUDIT_LOG");
            //log.info("AUDIT_LOG"); 


            // Only send to ActiveMQ if status is SUCCESS
            //if ("SUCCESS".equalsIgnoreCase(status)) {
//            Map<String, Object> message = new HashMap<>();
            Map<String, Object> message = new LinkedHashMap<>();
            message.put("timestamp", Instant.now().toString());
            message.put("action", action);
            message.put("paymentStatus", paymentStatus.toString());
            message.put("user", user);
            message.put("service", service);
            message.put("correlationId", correlationId);
            message.put("details", details.toString());
                        

            try {
                jmsTemplate.convertAndSend("audit.logs", message);
                
            } catch (Exception e) {
                auditLog.error("AUDIT_LOG_FAILED | Could not send to broker | correlationId={} | error={}", correlationId, e.getMessage());
            	//log.error("AUDIT_LOG_FAILED | Could not send to broker | correlationId={} | error={}", correlationId, e.getMessage());
            	
            }
            //}

        } finally {
            MDC.clear(); // Always clear after logging
        }
    }
}
