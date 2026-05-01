package com.example.ThreatFlow.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for extracted IOCs from API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedIOCDTO {

    @JsonProperty("indicator")
    private String indicator;

    @JsonProperty("type")
    private String type; // IP_ADDRESS or DOMAIN

    @JsonProperty("source")
    private String source; // AbuseIPDB or AlienVault

    @JsonProperty("description")
    private String description;

    @JsonProperty("reportCount")
    private Integer reportCount;

    @JsonProperty("lastReportedBy")
    private String lastReportedBy;
}
