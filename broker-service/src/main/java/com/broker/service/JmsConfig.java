package com.broker.service;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
public class JmsConfig {

	@Bean
	public ActiveMQConnectionFactory connectionFactory() {
	    String brokerUrl = System.getenv().getOrDefault("SPRING_ACTIVEMQ_BROKER_URL", "tcp://localhost:61616");
	    String user = System.getenv().getOrDefault("SPRING_ACTIVEMQ_USER", "admin");
	    String password = System.getenv().getOrDefault("SPRING_ACTIVEMQ_PASSWORD", "admin");

	    ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
	    factory.setBrokerURL(brokerUrl);
	    factory.setUserName(user);
	    factory.setPassword(password);
	    return factory;
	}


    @Bean
    public JmsComponent jmsComponent(ActiveMQConnectionFactory connectionFactory) {
        JmsComponent jmsComponent = new JmsComponent();
        jmsComponent.setConnectionFactory(connectionFactory);
        return jmsComponent;
    }
    
    @Bean
    public MappingJackson2MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT); // send as JSON
        converter.setTypeIdPropertyName("_type");
        return converter;
    }
}
