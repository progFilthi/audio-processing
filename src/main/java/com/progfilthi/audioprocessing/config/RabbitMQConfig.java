package com.progfilthi.audioprocessing.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * RabbitMQ Configuration for Spring Boot 4
 * Uses JacksonJsonMessageConverter (NOT Jackson2JsonMessageConverter)
 * Spring Boot auto-injects ObjectMapper with JavaTimeModule
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.beat-processing}")
    public String beatProcessingQueue;

    @Value("${rabbitmq.exchange.beat}")
    public String beatExchange;

    @Value("${rabbitmq.routing.key.beat-processing}")
    public String beatProcessingRoutingKey;

    @Bean
    public Queue beatProcessingQueue() {
        return new Queue(beatProcessingQueue, true); // durable queue
    }

    @Bean
    public TopicExchange beatExchange() {
        return new TopicExchange(beatExchange);
    }

    @Bean
    public Binding beatProcessingBinding() {
        return BindingBuilder
                .bind(beatProcessingQueue())
                .to(beatExchange())
                .with(beatProcessingRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new JacksonJsonMessageConverter((JsonMapper) objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}