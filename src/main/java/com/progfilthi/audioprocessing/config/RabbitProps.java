package com.progfilthi.audioprocessing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq")
public record RabbitProps(
        String beatProcessingQueue,
        String beatExchange,
        String beatProcessingRoutingKey

) {


}
