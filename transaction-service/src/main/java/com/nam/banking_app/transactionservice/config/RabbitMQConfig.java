/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.config.RabbitMQConfig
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
package com.nam.banking_app.transactionservice.config;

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
    public static final String ROUTING_KEY_RESULT = "transfer.result";
    public static final String TRANSFER_RESULT_QUEUE = "transfer_result_queue";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue resultQueue() {
        return new Queue(TRANSFER_RESULT_QUEUE);
    }

    @Bean
    public Binding bindingResult() {
        return BindingBuilder.bind(this.resultQueue()).to(this.exchange()).with(ROUTING_KEY_RESULT);
    }

    @Bean
    public MessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(this.converter());
        return rabbitTemplate;
    }
}

