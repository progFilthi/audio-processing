package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatProcessingDto;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BeatProcessingConsumer {

    private final BeatProcessingOrchestrator processingOrchestrator;

    @RabbitListener(queues = "${rabbitmq.queue.beat-processing}")
    public void handleBeatProcessing(
            BeatProcessingDto message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag) {

        log.info("Received processing message for beat ID: {}", message.BeatId());
        try {
            // Delegate to orchestrator
            processingOrchestrator.process(
                    message.BeatId(),
                    message.originalPath(),
                    message.originalFileName()
            );

            // Manual acknowledgment
            channel.basicAck(tag, false);
            log.info("Message acknowledged for beat ID: {}", message.BeatId());
        } catch (Exception e) {
            log.error("Processing failed for beat ID: {}", message.BeatId(), e);
            try {
                // Reject and requeue
                channel.basicNack(tag, false, true);
            } catch (Exception ackError) {
                log.error("Failed to NACK message", ackError);
            }
        }
    }
}
