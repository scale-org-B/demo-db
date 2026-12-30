package com.broker.service.consprod;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.BytesMessage;
import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.ObjectMessage;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;

public class FcsReceiver {
	public static void main(String[] args) throws JMSException {

		ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
		Connection connection = factory.createConnection();
		connection.start();

		Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
		Destination queue = session.createQueue("fcs.in.rest");

		MessageConsumer consumer = session.createConsumer(queue);
		Message message = consumer.receive(5000); // wait up to 5 seconds

		if (message instanceof TextMessage) {
			String text = ((TextMessage) message).getText();
			System.out.println("Received TextMessage:\n" + text);
		} else if (message instanceof ObjectMessage) {
			ObjectMessage objMsg = (ObjectMessage) message;
			Object obj = objMsg.getObject();
			System.out.println("Received ObjectMessage:\n" + obj);
		} else if (message instanceof BytesMessage) {
			BytesMessage bytesMsg = (BytesMessage) message;
			byte[] data = new byte[(int) bytesMsg.getBodyLength()];
			bytesMsg.readBytes(data);
			System.out.println("Received BytesMessage:\n" + new String(data));
		} else if (message != null) {
			System.out.println("Received unknown message type: " + message.getClass().getName());
		} else {
			System.out.println("No message received within the timeout.");
		}

		session.close();
		connection.close();
	}
}
