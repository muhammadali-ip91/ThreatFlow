package com.example.ThreatFlow.services;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.kafka.KafkaProducerService;
import com.example.ThreatFlow.utils.IOCValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Processing Service
 * Validates and filters IOCs before sending to ranking service
 */
@Slf4j
@Service
public class ProcessingService {

    private final KafkaProducerService kafkaProducerService;

    public ProcessingService(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Process and validate IOC
     */
    public void processIOC(ExtractedIOCDTO ioc) {
        log.info("Processing IOC: {}", ioc.getIndicator());
        
        try {
            // Step 1: Validate the IOC
            if (!IOCValidator.isValidIOC(ioc.getIndicator())) {
                log.warn("Invalid IOC format: {}", ioc.getIndicator());
                return;
            }
            
            // Step 2: Determine IOC type if not already set
            if (ioc.getType() == null || ioc.getType().isEmpty()) {
                String iocType = IOCValidator.determineIOCType(ioc.getIndicator());
                ioc.setType(iocType);
            }
            
            // Step 3: Filter out private IP addresses (optional)
            if (isPrivateIP(ioc.getIndicator())) {
                log.info("Filtering out private IP address: {}", ioc.getIndicator());
                return;
            }
            
            // Step 4: Validate source
            if (ioc.getSource() == null || ioc.getSource().isEmpty()) {
                log.warn("IOC source not specified: {}", ioc.getIndicator());
                return;
            }
            
            log.info("IOC validation passed: {} (Type: {}, Source: {})", 
                    ioc.getIndicator(), ioc.getType(), ioc.getSource());
            
            // Step 5: Send to ranking topic
            kafkaProducerService.sendToRankingTopic(ioc);
            
        } catch (Exception e) {
            log.error("Error processing IOC: {}", e.getMessage());
        }
    }

    /**
     * Check if IP is private
     */
    private boolean isPrivateIP(String ip) {
        if (!IOCValidator.isValidIPAddress(ip)) {
            return false;
        }
        
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        
        try {
            int firstOctet = Integer.parseInt(parts[0]);
            int secondOctet = Integer.parseInt(parts[1]);
            
            // Check for private IP ranges
            // 10.0.0.0 - 10.255.255.255
            if (firstOctet == 10) {
                return true;
            }
            
            // 172.16.0.0 - 172.31.255.255
            if (firstOctet == 172 && secondOctet >= 16 && secondOctet <= 31) {
                return true;
            }
            
            // 192.168.0.0 - 192.168.255.255
            if (firstOctet == 192 && secondOctet == 168) {
                return true;
            }
            
            // 127.0.0.0 - 127.255.255.255 (Loopback)
            if (firstOctet == 127) {
                return true;
            }
            
            // 169.254.0.0 - 169.254.255.255 (Link-local)
            if (firstOctet == 169 && secondOctet == 254) {
                return true;
            }
        } catch (NumberFormatException e) {
            log.error("Error parsing IP address: {}", e.getMessage());
        }
        
        return false;
    }
}
