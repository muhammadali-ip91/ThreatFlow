package com.example.ThreatFlow.controllers;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.services.ExtractionService;
import com.example.ThreatFlow.services.IngestionService;
import com.example.ThreatFlow.kafka.KafkaProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Ingestion Controller
 * Handles API endpoints for data ingestion from external sources
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ingestion")
public class IngestionController {

    private final IngestionService ingestionService;
    private final ExtractionService extractionService;
    private final KafkaProducerService kafkaProducerService;

    public IngestionController(IngestionService ingestionService,
                              ExtractionService extractionService,
                              KafkaProducerService kafkaProducerService) {
        this.ingestionService = ingestionService;
        this.extractionService = extractionService;
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Ingest data from AbuseIPDB API
     */
    @PostMapping("/abuseipdb")
    public Mono<ResponseEntity<Map<String, Object>>> ingestFromAbuseIPDB(@RequestParam String ipAddress) {
        log.info("Ingesting data from AbuseIPDB for IP: {}", ipAddress);
        
        return ingestionService.fetchFromAbuseIPDB(ipAddress)
                .map(response -> {
                    List<ExtractedIOCDTO> iocs = extractionService.extractFromAbuseIPDB(response);
                    
                    // Publish to Kafka
                    iocs.forEach(kafkaProducerService::sendToExtractionTopic);
                    
                    Map<String, Object> result = new HashMap<>();
                    result.put("status", "success");
                    result.put("source", "AbuseIPDB");
                    result.put("iocs_extracted", iocs.size());
                    result.put("data", iocs);
                    
                    return ResponseEntity.ok(result);
                })
                .onErrorResume(error -> {
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("status", "error");
                    errorResult.put("message", error.getMessage());
                    return Mono.just(ResponseEntity.status(500).body(errorResult));
                });
    }

    /**
     * Ingest data from AlienVault OTX API
     */
    @PostMapping("/alienvault")
    public Mono<ResponseEntity<Map<String, Object>>> ingestFromAlienVault() {
        log.info("Ingesting data from AlienVault OTX");
        
        return ingestionService.fetchFromAlienVault()
                .map(response -> {
                    List<ExtractedIOCDTO> iocs = extractionService.extractFromAlienVault(response);
                    
                    // Publish to Kafka
                    iocs.forEach(kafkaProducerService::sendToExtractionTopic);
                    
                    Map<String, Object> result = new HashMap<>();
                    result.put("status", "success");
                    result.put("source", "AlienVault");
                    result.put("iocs_extracted", iocs.size());
                    result.put("data", iocs);
                    
                    return ResponseEntity.ok(result);
                })
                .onErrorResume(error -> {
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("status", "error");
                    errorResult.put("message", error.getMessage());
                    return Mono.just(ResponseEntity.status(500).body(errorResult));
                });
    }

    /**
     * Ingest data from all sources
     */
    @PostMapping("/all")
    public Mono<ResponseEntity<Map<String, Object>>> ingestFromAllSources() {
        log.info("Ingesting data from all sources");
        
        return ingestionService.fetchFromAllSources()
                .map(response -> {
                    List<ExtractedIOCDTO> abuseIPDBIOCs = extractionService.extractFromAbuseIPDB(response);
                    List<ExtractedIOCDTO> alienVaultIOCs = extractionService.extractFromAlienVault(response);
                    
                    // Publish all to Kafka
                    abuseIPDBIOCs.forEach(kafkaProducerService::sendToExtractionTopic);
                    alienVaultIOCs.forEach(kafkaProducerService::sendToExtractionTopic);
                    
                    Map<String, Object> result = new HashMap<>();
                    result.put("status", "success");
                    result.put("total_iocs_extracted", abuseIPDBIOCs.size() + alienVaultIOCs.size());
                    result.put("abuseipdb_count", abuseIPDBIOCs.size());
                    result.put("alienvault_count", alienVaultIOCs.size());
                    
                    return ResponseEntity.ok(result);
                })
                .onErrorResume(error -> {
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("status", "error");
                    errorResult.put("message", error.getMessage());
                    return Mono.just(ResponseEntity.status(500).body(errorResult));
                });
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "ThreatFlow Ingestion Service");
        return ResponseEntity.ok(response);
    }
}
