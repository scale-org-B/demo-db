package com.broker.service.consprod;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;

public class FcsSender {
    public static void main(String[] args) throws JMSException {
    	
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        Connection connection = factory.createConnection();
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        //Destination queue = session.createQueue("fcs.out.rest");
        Destination queue = session.createQueue("fcs.out.rest");

        MessageProducer producer = session.createProducer(queue);

        String xmlMessage = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<FraudCheckResponse>\n" +
                "  <transactionId>d81a101e-0934-4b75-9f35-ff9c4f6fa7b3</transactionId>\n" +
                "  <isFraud>true</isFraud>\n" +
                "  <reason>Data do not matching</reason>\n" +
                "</FraudCheckResponse>";


        TextMessage message = session.createTextMessage(xmlMessage);
        producer.send(message);

        System.out.println("Message sent to broker!");
        session.close();
        connection.close();
    }
}
