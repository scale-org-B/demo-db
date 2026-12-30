package com.broker.service.consprod;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;

public class PpsJmsSender {
    public static void main(String[] args) throws JMSException {
    	
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Destination queue = session.createQueue("pps.out");

        MessageProducer producer = session.createProducer(queue);
        
        String jsonMessage = "{\n" +
        	    "  \"transactionId\": \"654321\",\n" +
        	    "  \"payerName\": \"Chang Imagine\",\n" +
        	    "  \"payerCountryCode\": \"CUB\",\n" +
        	    "  \"payerBank\": \"BANK OF KUNLUN\",\n" +
        	    "  \"payerAccount\": \"1234567890\",\n" +
        	    "  \"payeeName\": \"Jane Doe\",\n" +
        	    "  \"payeeCountryCode\": \"USA\",\n" +
        	    "  \"payeeBank\": \"Chase Bank\",\n" +
        	    "  \"payeeAccount\": \"1234567890\",\n" +
        	    "  \"paymentInstruction\": \"Regular Transfer\",\n" +
        	    "  \"executionDate\": \"2025-05-07\",\n" +
        	    "  \"amount\": \"1234.56\",\n" +
        	    "  \"currency\": \"USD\",\n" +
        	    "  \"creationTimestamp\": \"2025-05-07T12:00:00Z\"\n" +
        	    "}";

        TextMessage message = session.createTextMessage(jsonMessage);
        producer.send(message);

        System.out.println("Message sent to broker!");
        session.close();
        connection.close();
    }
}
