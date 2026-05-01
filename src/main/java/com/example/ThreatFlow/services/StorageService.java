package com.example.ThreatFlow.services;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.models.IOC;
import com.example.ThreatFlow.repositories.IOCRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Storage Service
 * Stores IOCs in MySQL database
 */
@Slf4j
@Service
public class StorageService {

    private final IOCRepository iocRepository;

    public StorageService(IOCRepository iocRepository) {
        this.iocRepository = iocRepository;
    }

    /**
     * Store IOC in database
     */
    @Transactional
    public void storeIOC(ExtractedIOCDTO dto) {
        log.info("Storing IOC in database: {}", dto.getIndicator());
        
        try {
            // Check if IOC already exists
            Optional<IOC> existingIOC = iocRepository.findByIndicator(dto.getIndicator());
            
            if (existingIOC.isPresent()) {
                // Update existing IOC
                IOC ioc = existingIOC.get();
                ioc.setReportCount(ioc.getReportCount() + (dto.getReportCount() != null ? dto.getReportCount() : 1));
                ioc.setLastReportedBy(dto.getLastReportedBy());
                ioc.setUpdatedAt(LocalDateTime.now());
                
                iocRepository.save(ioc);
                log.info("Updated existing IOC: {}", dto.getIndicator());
            } else {
                // Create new IOC
                IOC ioc = new IOC();
                ioc.setIndicator(dto.getIndicator());
                ioc.setType(IOC.IOCType.valueOf(dto.getType()));
                ioc.setSource(dto.getSource());
                ioc.setSeverityScore(0); // Will be updated by ranking service
                ioc.setDescription(dto.getDescription());
                ioc.setReportCount(dto.getReportCount() != null ? dto.getReportCount() : 1);
                ioc.setLastReportedBy(dto.getLastReportedBy());
                ioc.setIsActive(true);
                
                iocRepository.save(ioc);
                log.info("Created new IOC: {}", dto.getIndicator());
            }
        } catch (Exception e) {
            log.error("Error storing IOC: {}", e.getMessage());
            throw new RuntimeException("Failed to store IOC: " + e.getMessage());
        }
    }

    /**
     * Store IOC with final severity score
     */
    @Transactional
    public void storeIOCFinal(ExtractedIOCDTO dto) {
        log.info("Final storage of IOC: {}", dto.getIndicator());
        
        try {
            Optional<IOC> existingIOC = iocRepository.findByIndicator(dto.getIndicator());
            
            if (existingIOC.isPresent()) {
                IOC ioc = existingIOC.get();
                ioc.setDescription(dto.getDescription());
                ioc.setUpdatedAt(LocalDateTime.now());
                
                iocRepository.save(ioc);
                log.info("IOC finalized and stored: {}", dto.getIndicator());
            } else {
                log.warn("IOC not found for final storage: {}", dto.getIndicator());
            }
        } catch (Exception e) {
            log.error("Error in final storage: {}", e.getMessage());
        }
    }

    /**
     * Update IOC severity score
     */
    @Transactional
    public void updateSeverityScore(String indicator, Integer severityScore) {
        log.info("Updating severity score for IOC: {}, Score: {}", indicator, severityScore);
        
        try {
            Optional<IOC> ioc = iocRepository.findByIndicator(indicator);
            
            if (ioc.isPresent()) {
                IOC existingIOC = ioc.get();
                existingIOC.setSeverityScore(severityScore);
                existingIOC.setUpdatedAt(LocalDateTime.now());
                
                iocRepository.save(existingIOC);
                log.info("Severity score updated: {}", indicator);
            } else {
                log.warn("IOC not found for severity update: {}", indicator);
            }
        } catch (Exception e) {
            log.error("Error updating severity score: {}", e.getMessage());
        }
    }

    /**
     * Get IOC by indicator
     */
    public Optional<IOC> getIOC(String indicator) {
        return iocRepository.findByIndicator(indicator);
    }

    /**
     * Deactivate IOC
     */
    @Transactional
    public void deactivateIOC(String indicator) {
        log.info("Deactivating IOC: {}", indicator);
        
        try {
            Optional<IOC> ioc = iocRepository.findByIndicator(indicator);
            
            if (ioc.isPresent()) {
                IOC existingIOC = ioc.get();
                existingIOC.setIsActive(false);
                existingIOC.setUpdatedAt(LocalDateTime.now());
                
                iocRepository.save(existingIOC);
                log.info("IOC deactivated: {}", indicator);
            }
        } catch (Exception e) {
            log.error("Error deactivating IOC: {}", e.getMessage());
        }
    }
}
