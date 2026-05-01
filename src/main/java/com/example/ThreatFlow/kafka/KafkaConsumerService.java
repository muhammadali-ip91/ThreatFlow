package com.example.ThreatFlow.kafka;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.services.ProcessingService;
import com.example.ThreatFlow.services.RankingService;
import com.example.ThreatFlow.services.StorageService;
import com.example.ThreatFlow.utils.IOCValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka Consumer Service
 * Consumes IOCs from Kafka topics and processes them
 */
@Slf4j
@Service
public class KafkaConsumerService {

    private final ProcessingService processingService;
    private final RankingService rankingService;
    private final StorageService storageService;

    public KafkaConsumerService(ProcessingService processingService, 
                               RankingService rankingService,
                               StorageService storageService) {
        this.processingService = processingService;
        this.rankingService = rankingService;
        this.storageService = storageService;
    }

    /**
     * Consume IOCs from extraction topic
     */
    @KafkaListener(topics = "ioc-extraction", groupId = "threatflow-consumer-group")
    public void consumeFromExtractionTopic(ExtractedIOCDTO ioc) {
        log.info("Consuming IOC from extraction topic: {}", ioc.getIndicator());
        
        try {
            // Validate and process the IOC
            if (IOCValidator.isValidIOC(ioc.getIndicator())) {
                processingService.processIOC(ioc);
            } else {
                log.warn("Invalid IOC received: {}", ioc.getIndicator());
            }
        } catch (Exception e) {
            log.error("Error processing IOC from extraction topic: {}", e.getMessage());
        }
    }

    /**
     * Consume IOCs from processing topic
     */
    @KafkaListener(topics = "ioc-processing", groupId = "threatflow-consumer-group")
    public void consumeFromProcessingTopic(ExtractedIOCDTO ioc) {
        log.info("Consuming IOC from processing topic: {}", ioc.getIndicator());
        
        try {
            // Send to ranking service
            rankingService.rankIOC(ioc);
        } catch (Exception e) {
            log.error("Error ranking IOC: {}", e.getMessage());
        }
    }

    /**
     * Consume IOCs from ranking topic
     */
    @KafkaListener(topics = "ioc-ranking", groupId = "threatflow-consumer-group")
    public void consumeFromRankingTopic(ExtractedIOCDTO ioc) {
        log.info("Consuming IOC from ranking topic: {}", ioc.getIndicator());
        
        try {
            // Store the IOC in database
            storageService.storeIOC(ioc);
        } catch (Exception e) {
            log.error("Error storing IOC: {}", e.getMessage());
        }
    }

    /**
     * Consume IOCs from storage topic
     */
    @KafkaListener(topics = "ioc-storage", groupId = "threatflow-consumer-group")
    public void consumeFromStorageTopic(ExtractedIOCDTO ioc) {
        log.info("Consuming IOC from storage topic: {}", ioc.getIndicator());
        
        try {
            // Final storage operation
            storageService.storeIOCFinal(ioc);
            log.info("IOC successfully stored: {}", ioc.getIndicator());
        } catch (Exception e) {
            log.error("Error in final storage of IOC: {}", e.getMessage());
        }
    }
}
