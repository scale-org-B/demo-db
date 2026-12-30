package com.broker.service;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.activemq.ActiveMQComponent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CamelActiveMQConfig {

    @Value("${CAMEL_ACTIVEMQ_BROKER_URL:tcp://localhost:61616}")
    private String brokerUrl;

    @Value("${SPRING_ACTIVEMQ_USER:admin}")
    private String username;

    @Value("${SPRING_ACTIVEMQ_PASSWORD:admin}")
    private String password;

    @Bean
    public ActiveMQComponent activeMQComponent() {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(brokerUrl);
        connectionFactory.setUserName(username);
        connectionFactory.setPassword(password);

        ActiveMQComponent component = new ActiveMQComponent();
        component.setConnectionFactory(connectionFactory);
        return component;
    }
}
