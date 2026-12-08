package com.taskflow.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "taskflow.notifications";
    public static final String EXCHANGE_NAME = "taskflow.events";
    public static final String ROUTING_KEY = "task.created";

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public DirectExchange taskExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Binding taskCreatedBinding(
            Queue notificationQueue,
            DirectExchange taskExchange
    ) {
        return BindingBuilder
                .bind(notificationQueue)
                .to(taskExchange)
                .with(ROUTING_KEY);
    }
}