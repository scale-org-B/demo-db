package com.broker.service.util;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import jakarta.annotation.PostConstruct;

@Component
public class AuditLogger {

    private static final Logger auditLog = LoggerFactory.getLogger("AUDIT");
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    public AuditLogger(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false); // keep insertion order
    }
    
//    @PostConstruct
//    public void init() {
//        auditLog.info("AUDIT_LOG_STARTUP_TEST");
//    }

    public void log(String action, PaymentStatus paymentStatus, String user, String service, String correlationId, Map<String, Object> details) {
        try {
            // Add MDC for log enrichment
            MDC.put("action", action);
            MDC.put("paymentStatus", paymentStatus.toString());
            MDC.put("user", user);
            MDC.put("service", service);
            MDC.put("correlationId", correlationId);
            MDC.put("details", details.toString());

            // Log to stdout / logback
            auditLog.info("AUDIT_LOG");

            // Construct ordered JSON payload
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("timestamp", Instant.now().toString());
            payload.put("action", action);
            payload.put("paymentStatus", paymentStatus.toString());
            payload.put("user", user);
            payload.put("service", service);
            payload.put("correlationId", correlationId);
            payload.put("details", details); // nested map, if LinkedHashMap, its order is also preserved

            String json = objectMapper.writeValueAsString(payload);

            // Send as TextMessage
            jmsTemplate.send("audit.logs", session -> session.createTextMessage(json));

        } catch (Exception e) {
            auditLog.error("AUDIT_LOG_FAILED | Could not send to broker | correlationId={} | error={}", correlationId, e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}
