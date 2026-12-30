package com.payment.consprod;

import org.apache.activemq.ActiveMQConnectionFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.dto.PaymentRequestDto;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;

public class ProdPpsOutRequestJms {

    public String sendPpsOutRequest(PaymentRequestDto payload) {
    	String brokerUrl = System.getenv().getOrDefault("CAMEL_ACTIVEMQ_BROKER_URL", "tcp://localhost:61616");
        ConnectionFactory factory = new ActiveMQConnectionFactory(brokerUrl);
        Connection connection = null;
        String jsonMessage = "";

        try {
            // Serialize DTO to JSON
            ObjectMapper objectMapper = new ObjectMapper();
            jsonMessage = objectMapper.writeValueAsString(payload);

            // Establish JMS connection
            connection = factory.createConnection();
            connection.start();

            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Destination queue = session.createQueue("pps.out.jms");

            MessageProducer producer = session.createProducer(queue);
            TextMessage message = session.createTextMessage(jsonMessage);
            producer.send(message);

            System.out.println("Message sent to broker: " + jsonMessage);

            session.close();
            connection.close();

        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to send message: " + e.getMessage();
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (JMSException e) {
                e.printStackTrace();
            }
        }

        return jsonMessage;
    }

}
