package com.example.ThreatFlow.kafka;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Kafka Producer Service
 * Publishes extracted IOCs to Kafka topics
 */
@Slf4j
@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, ExtractedIOCDTO> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, ExtractedIOCDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Send IOC to extraction topic
     */
    public void sendToExtractionTopic(ExtractedIOCDTO ioc) {
        log.info("Publishing IOC to extraction topic: {}", ioc.getIndicator());
        
        Message<ExtractedIOCDTO> message = MessageBuilder
                .withPayload(ioc)
                .setHeader(KafkaHeaders.TOPIC, "ioc-extraction")
                .setHeader(KafkaHeaders.KEY, ioc.getIndicator())
                .build();
        
        kafkaTemplate.send(message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully published IOC: {} to extraction topic", ioc.getIndicator());
                    } else {
                        log.error("Failed to publish IOC: {} to extraction topic", ioc.getIndicator(), ex);
                    }
                });
    }

    /**
     * Send IOC to processing topic
     */
    public void sendToProcessingTopic(ExtractedIOCDTO ioc) {
        log.info("Publishing IOC to processing topic: {}", ioc.getIndicator());
        
        Message<ExtractedIOCDTO> message = MessageBuilder
                .withPayload(ioc)
                .setHeader(KafkaHeaders.TOPIC, "ioc-processing")
                .setHeader(KafkaHeaders.KEY, ioc.getIndicator())
                .build();
        
        kafkaTemplate.send(message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully published IOC: {} to processing topic", ioc.getIndicator());
                    } else {
                        log.error("Failed to publish IOC: {} to processing topic", ioc.getIndicator(), ex);
                    }
                });
    }

    /**
     * Send IOC to ranking topic
     */
    public void sendToRankingTopic(ExtractedIOCDTO ioc) {
        log.info("Publishing IOC to ranking topic: {}", ioc.getIndicator());
        
        Message<ExtractedIOCDTO> message = MessageBuilder
                .withPayload(ioc)
                .setHeader(KafkaHeaders.TOPIC, "ioc-ranking")
                .setHeader(KafkaHeaders.KEY, ioc.getIndicator())
                .build();
        
        kafkaTemplate.send(message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully published IOC: {} to ranking topic", ioc.getIndicator());
                    } else {
                        log.error("Failed to publish IOC: {} to ranking topic", ioc.getIndicator(), ex);
                    }
                });
    }

    /**
     * Send IOC to storage topic
     */
    public void sendToStorageTopic(ExtractedIOCDTO ioc) {
        log.info("Publishing IOC to storage topic: {}", ioc.getIndicator());
        
        Message<ExtractedIOCDTO> message = MessageBuilder
                .withPayload(ioc)
                .setHeader(KafkaHeaders.TOPIC, "ioc-storage")
                .setHeader(KafkaHeaders.KEY, ioc.getIndicator())
                .build();
        
        kafkaTemplate.send(message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully published IOC: {} to storage topic", ioc.getIndicator());
                    } else {
                        log.error("Failed to publish IOC: {} to storage topic", ioc.getIndicator(), ex);
                    }
                });
    }
}
