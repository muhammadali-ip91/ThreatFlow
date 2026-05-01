package com.example.ThreatFlow.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

/**
 * Ingestion Service
 * Fetches threat intelligence data from external APIs (AbuseIPDB, AlienVault)
 */
@Slf4j
@Service
public class IngestionService {

    @Value("${abuseipdb.api.key}")
    private String abuseIPDBKey;

    @Value("${abuseipdb.api.url}")
    private String abuseIPDBUrl;

    @Value("${alienvault.api.key}")
    private String alienVaultKey;

    @Value("${alienvault.api.url}")
    private String alienVaultUrl;

    private final WebClient webClient;

    public IngestionService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * Fetch threat data from AbuseIPDB API
     */
    public Mono<String> fetchFromAbuseIPDB(String ipAddress) {
        log.info("Fetching threat data from AbuseIPDB for IP: {}", ipAddress);
        
        String uri = UriComponentsBuilder.fromUriString(abuseIPDBUrl)
            .queryParam("ipAddress", ipAddress)
            .queryParam("maxAgeInDays", 90)
            .toUriString();

        return webClient.get()
            .uri(uri)
                .header("Key", abuseIPDBKey)
                .header("Accept", "application/json")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("Error fetching from AbuseIPDB: {}", error.getMessage()))
                .onErrorReturn("{}");
    }

    /**
     * Fetch threat data from AlienVault OTX API
     */
    public Mono<String> fetchFromAlienVault() {
        log.info("Fetching threat data from AlienVault OTX");
        
        return webClient.get()
            .uri(alienVaultUrl)
                .header("X-OTX-API-KEY", alienVaultKey)
                .header("Accept", "application/json")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("Error fetching from AlienVault: {}", error.getMessage()))
                .onErrorReturn("{}");
    }

    /**
     * Fetch threat data from both sources
     */
    public Mono<String> fetchFromAllSources() {
        log.info("Fetching threat data from all sources");
        
        return Mono.zip(
                fetchFromAbuseIPDB("0.0.0.0"),
                fetchFromAlienVault()
        ).map(tuple -> {
            log.info("Successfully fetched data from all sources");
            return "{\"abuseipdb\": " + tuple.getT1() + ", \"alienvault\": " + tuple.getT2() + "}";
        });
    }
}
