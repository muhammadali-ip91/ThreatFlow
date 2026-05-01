package com.example.ThreatFlow.controllers;

import com.example.ThreatFlow.models.IOC;
import com.example.ThreatFlow.repositories.IOCRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Query Controller
 * Handles API endpoints for querying IOCs and analytics
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/query")
public class QueryController {

    private final IOCRepository iocRepository;

    public QueryController(IOCRepository iocRepository) {
        this.iocRepository = iocRepository;
    }

    /**
     * Get IOC by indicator
     */
    @GetMapping("/ioc/{indicator}")
    public ResponseEntity<Map<String, Object>> getIOC(@PathVariable String indicator) {
        log.info("Querying IOC: {}", indicator);
        
        Optional<IOC> ioc = iocRepository.findByIndicator(indicator);
        
        if (ioc.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("data", ioc.get());
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "not_found");
            response.put("message", "IOC not found: " + indicator);
            return ResponseEntity.status(404).body(response);
        }
    }

    /**
     * Get all IOCs by type
     */
    @GetMapping("/ioc/type/{type}")
    public ResponseEntity<Map<String, Object>> getIOCsByType(@PathVariable String type) {
        log.info("Querying IOCs by type: {}", type);
        
        try {
            IOC.IOCType iocType = IOC.IOCType.valueOf(type.toUpperCase());
            List<IOC> iocs = iocRepository.findByType(iocType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("type", type);
            response.put("count", iocs.size());
            response.put("data", iocs);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Invalid IOC type: " + type);
            return ResponseEntity.status(400).body(response);
        }
    }

    /**
     * Get all IOCs by source
     */
    @GetMapping("/ioc/source/{source}")
    public ResponseEntity<Map<String, Object>> getIOCsBySource(@PathVariable String source) {
        log.info("Querying IOCs by source: {}", source);
        
        List<IOC> iocs = iocRepository.findBySource(source);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("source", source);
        response.put("count", iocs.size());
        response.put("data", iocs);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get high severity IOCs
     */
    @GetMapping("/ioc/severity/{threshold}")
    public ResponseEntity<Map<String, Object>> getHighSeverityIOCs(@PathVariable Integer threshold) {
        log.info("Querying IOCs with severity >= {}", threshold);
        
        List<IOC> iocs = iocRepository.findHighSeverityIOCs(threshold);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("threshold", threshold);
        response.put("count", iocs.size());
        response.put("data", iocs);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get recent IOCs
     */
    @GetMapping("/ioc/recent")
    public ResponseEntity<Map<String, Object>> getRecentIOCs(@RequestParam(defaultValue = "24") Integer hours) {
        log.info("Querying recent IOCs (last {} hours)", hours);
        
        LocalDateTime date = LocalDateTime.now().minusHours(hours);
        List<IOC> iocs = iocRepository.findRecentIOCs(date);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("hours", hours);
        response.put("count", iocs.size());
        response.put("data", iocs);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get all active IOCs
     */
    @GetMapping("/ioc/active")
    public ResponseEntity<Map<String, Object>> getActiveIOCs() {
        log.info("Querying all active IOCs");
        
        List<IOC> iocs = iocRepository.findByIsActiveTrue();
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("count", iocs.size());
        response.put("data", iocs);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        log.info("Generating analytics");
        
        Long totalIOCs = iocRepository.count();
        Long ipCount = iocRepository.countByType(IOC.IOCType.IP_ADDRESS);
        Long domainCount = iocRepository.countByType(IOC.IOCType.DOMAIN);
        Long abuseIPDBCount = iocRepository.countBySource("AbuseIPDB");
        Long alienVaultCount = iocRepository.countBySource("AlienVault");
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("total_iocs", totalIOCs);
        response.put("by_type", Map.of(
                "ip_address", ipCount,
                "domain", domainCount
        ));
        response.put("by_source", Map.of(
                "AbuseIPDB", abuseIPDBCount,
                "AlienVault", alienVaultCount
        ));
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "ThreatFlow Query Service");
        return ResponseEntity.ok(response);
    }
}
