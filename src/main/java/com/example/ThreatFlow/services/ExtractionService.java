package com.example.ThreatFlow.services;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.utils.IOCValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Extraction Service
 * Parses JSON responses from external APIs and extracts IOCs (IPs and domains)
 */
@Slf4j
@Service
public class ExtractionService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extract IOCs from AbuseIPDB response
     */
    public List<ExtractedIOCDTO> extractFromAbuseIPDB(String jsonResponse) {
        List<ExtractedIOCDTO> iocs = new ArrayList<>();
        
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            if (root.has("data")) {
                JsonNode data = root.get("data");
                
                String ipAddress = data.get("ipAddress").asText();
                Integer abuseConfidenceScore = data.get("abuseConfidenceScore").asInt();
                Integer totalReports = data.get("totalReports").asInt();
                String usageType = data.get("usageType").asText();
                
                if (IOCValidator.isValidIPAddress(ipAddress)) {
                    ExtractedIOCDTO ioc = new ExtractedIOCDTO();
                    ioc.setIndicator(ipAddress);
                    ioc.setType("IP_ADDRESS");
                    ioc.setSource("AbuseIPDB");
                    ioc.setDescription("Abuse Confidence Score: " + abuseConfidenceScore + ", Usage Type: " + usageType);
                    ioc.setReportCount(totalReports);
                    ioc.setLastReportedBy("AbuseIPDB");
                    
                    iocs.add(ioc);
                    log.info("Extracted IOC from AbuseIPDB: {}", ipAddress);
                }
            }
        } catch (Exception e) {
            log.error("Error extracting IOCs from AbuseIPDB response: {}", e.getMessage());
        }
        
        return iocs;
    }

    /**
     * Extract IOCs from AlienVault OTX response
     */
    public List<ExtractedIOCDTO> extractFromAlienVault(String jsonResponse) {
        List<ExtractedIOCDTO> iocs = new ArrayList<>();
        
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            if (root.has("results")) {
                JsonNode results = root.get("results");
                
                if (results.isArray()) {
                    results.forEach(pulse -> {
                        if (pulse.has("indicators")) {
                            pulse.get("indicators").forEach(indicator -> {
                                String indicatorValue = indicator.get("indicator").asText();
                                String indicatorType = indicator.get("type").asText();
                                
                                // Map OTX types to our types
                                String iocType = mapOTXTypeToIOCType(indicatorType);
                                
                                if (!iocType.equals("UNKNOWN") && IOCValidator.isValidIOC(indicatorValue)) {
                                    ExtractedIOCDTO ioc = new ExtractedIOCDTO();
                                    ioc.setIndicator(indicatorValue);
                                    ioc.setType(iocType);
                                    ioc.setSource("AlienVault");
                                    ioc.setDescription("AlienVault OTX Indicator - Type: " + indicatorType);
                                    ioc.setReportCount(1);
                                    ioc.setLastReportedBy("AlienVault");
                                    
                                    iocs.add(ioc);
                                    log.info("Extracted IOC from AlienVault: {} ({})", indicatorValue, iocType);
                                }
                            });
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("Error extracting IOCs from AlienVault response: {}", e.getMessage());
        }
        
        return iocs;
    }

    /**
     * Map OTX indicator types to our IOC types
     */
    private String mapOTXTypeToIOCType(String otxType) {
        return switch (otxType) {
            case "IPv4", "IPv6" -> "IP_ADDRESS";
            case "domain", "hostname" -> "DOMAIN";
            default -> "UNKNOWN";
        };
    }

    /**
     * Extract IOCs from multiple sources
     */
    public List<ExtractedIOCDTO> extractFromMultipleSources(String abuseIPDBResponse, String alienVaultResponse) {
        List<ExtractedIOCDTO> allIOCs = new ArrayList<>();
        
        allIOCs.addAll(extractFromAbuseIPDB(abuseIPDBResponse));
        allIOCs.addAll(extractFromAlienVault(alienVaultResponse));
        
        log.info("Total IOCs extracted: {}", allIOCs.size());
        return allIOCs;
    }
}
