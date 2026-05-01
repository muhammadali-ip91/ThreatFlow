package com.example.ThreatFlow.services;

import com.example.ThreatFlow.dto.ExtractedIOCDTO;
import com.example.ThreatFlow.dto.RankingRequestDTO;
import com.example.ThreatFlow.dto.RankingResponseDTO;
import com.example.ThreatFlow.kafka.KafkaProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Ranking Service
 * Sends IOCs to external ranking API and receives severity scores
 */
@Slf4j
@Service
public class RankingService {

    @Value("${ranking.api.url}")
    private String rankingApiUrl;

    private final WebClient webClient;
    private final KafkaProducerService kafkaProducerService;

    public RankingService(WebClient.Builder webClientBuilder, KafkaProducerService kafkaProducerService) {
        this.webClient = webClientBuilder.build();
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Rank IOC by calling external ranking API
     */
    public void rankIOC(ExtractedIOCDTO ioc) {
        log.info("Ranking IOC: {}", ioc.getIndicator());
        
        try {
            // Create ranking request
            RankingRequestDTO rankingRequest = new RankingRequestDTO();
            rankingRequest.setIndicator(ioc.getIndicator());
            rankingRequest.setType(ioc.getType());
            rankingRequest.setSource(ioc.getSource());
            rankingRequest.setDescription(ioc.getDescription());
            
            // Call ranking API
            callRankingAPI(rankingRequest)
                    .subscribe(
                            response -> {
                                log.info("Received ranking response for IOC: {}, Score: {}", 
                                        ioc.getIndicator(), response.getSeverityScore());
                                
                                // Update IOC with severity score
                                ioc.setDescription(response.getRecommendation());
                                
                                // Send to storage topic
                                kafkaProducerService.sendToStorageTopic(ioc);
                            },
                            error -> {
                                log.error("Error ranking IOC: {}", error.getMessage());
                                // Use default score if ranking API fails
                                ioc.setDescription("Ranking API unavailable - using default score");
                                kafkaProducerService.sendToStorageTopic(ioc);
                            }
                    );
        } catch (Exception e) {
            log.error("Error in rankIOC: {}", e.getMessage());
        }
    }

    /**
     * Call external ranking API
     */
    private Mono<RankingResponseDTO> callRankingAPI(RankingRequestDTO request) {
        log.info("Calling ranking API for indicator: {}", request.getIndicator());
        
        return webClient.post()
                .uri(rankingApiUrl)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(RankingResponseDTO.class)
                .doOnError(error -> log.error("Ranking API error: {}", error.getMessage()))
                .onErrorResume(error -> {
                    // Return default response if API fails
                    RankingResponseDTO defaultResponse = new RankingResponseDTO();
                    defaultResponse.setIndicator(request.getIndicator());
                    defaultResponse.setSeverityScore(50); // Default medium score
                    defaultResponse.setRiskLevel("MEDIUM");
                    defaultResponse.setRecommendation("Default ranking applied due to API unavailability");
                    return Mono.just(defaultResponse);
                });
    }

    /**
     * Get severity level based on score
     */
    public String getSeverityLevel(Integer score) {
        if (score >= 80) {
            return "CRITICAL";
        } else if (score >= 60) {
            return "HIGH";
        } else if (score >= 40) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }
}
