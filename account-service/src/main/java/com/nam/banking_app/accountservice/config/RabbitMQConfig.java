/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.Module
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
 *  com.nam.banking_app.accountservice.config.RabbitMQConfig
 *  org.springframework.amqp.core.AmqpTemplate
 *  org.springframework.amqp.core.Binding
 *  org.springframework.amqp.core.BindingBuilder
 *  org.springframework.amqp.core.Queue
 *  org.springframework.amqp.core.TopicExchange
 *  org.springframework.amqp.rabbit.connection.ConnectionFactory
 *  org.springframework.amqp.rabbit.core.RabbitTemplate
 *  org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
 *  org.springframework.amqp.support.converter.MessageConverter
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 */
package com.nam.banking_app.accountservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "banking_exchange";
    public static final String ROUTING_KEY_REQUEST = "transfer.request";
    public static final String TRANSFER_REQUEST_QUEUE = "transfer_request_queue";
    public static final String ROUTING_KEY_ROLLBACK = "transfer.rollback";
    public static final String TRANSFER_ROLLBACK_QUEUE = "transfer_rollback_queue";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue requestQueue() {
        return new Queue(TRANSFER_REQUEST_QUEUE);
    }

    @Bean
    public Queue rollbackQueue() {
        return new Queue(TRANSFER_ROLLBACK_QUEUE);
    }

    @Bean
    public Binding bindingRequest() {
        return BindingBuilder.bind(this.requestQueue()).to(this.exchange()).with(ROUTING_KEY_REQUEST);
    }

    @Bean
    public Binding bindingRollback() {
        return BindingBuilder.bind(this.rollbackQueue()).to(this.exchange()).with(ROUTING_KEY_ROLLBACK);
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }
}

