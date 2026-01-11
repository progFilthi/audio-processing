package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.config.RabbitProps;
import com.progfilthi.audioprocessing.dtos.BeatProcessingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitProps rabbitProps;

    public void publishProcessingRequest(BeatProcessingDto message) {
        try {
            rabbitTemplate.convertAndSend(
                    rabbitProps.beatExchange(),
                    rabbitProps.beatProcessingRoutingKey(),
                    message
            );
            log.info("Published processing request for beat ID: {}", message.BeatId());
        } catch (Exception e) {
            log.error("Failed to publish message for beat ID: {}", message.BeatId(), e);
            throw new RuntimeException("Message publishing failed", e);
        }
    }
}
