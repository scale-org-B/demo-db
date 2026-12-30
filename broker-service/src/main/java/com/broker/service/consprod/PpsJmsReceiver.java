package com.broker.service.consprod;

import org.apache.activemq.ActiveMQConnectionFactory;

import jakarta.jms.*;


public class PpsJmsReceiver {
    public static void main(String[] args) {
        Connection connection = null;

        try {
            // 1. Create a connection factory
            ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

            // 2. Create a connection
            connection = factory.createConnection();
            connection.start();

            // 3. Create a session (no transaction, auto-acknowledge)
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

            // 4. Define the queue
            Destination queue = session.createQueue("pps.in");

            // 5. Create the consumer
            MessageConsumer consumer = session.createConsumer(queue);

            // 6. Receive message (timeout in milliseconds)
            Message message = consumer.receive(5000); // waits up to 5 seconds

            // 7. Process the message
            if (message != null) {
                System.out.println("Received JMS message of type: " + message.getClass().getName());

                if (message instanceof TextMessage) {
                    System.out.println("Text content: " + ((TextMessage) message).getText());
                } else if (message instanceof BytesMessage) {
                    BytesMessage bytesMessage = (BytesMessage) message;
                    byte[] data = new byte[(int) bytesMessage.getBodyLength()];
                    bytesMessage.readBytes(data);
                    System.out.println("Bytes content: " + new String(data));
                } else {
                    System.out.println("Unhandled message type.");
                }
            } else {
                System.out.println("No message received.");
            }


            // 8. Clean up
            session.close();
            connection.close();

        } catch (JMSException e) {
            e.printStackTrace();
        }
    }
}
