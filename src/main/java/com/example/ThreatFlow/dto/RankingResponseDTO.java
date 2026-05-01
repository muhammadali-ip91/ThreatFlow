package com.example.ThreatFlow.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Ranking API Response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingResponseDTO {

    @JsonProperty("indicator")
    private String indicator;

    @JsonProperty("severityScore")
    private Integer severityScore;

    @JsonProperty("riskLevel")
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL

    @JsonProperty("recommendation")
    private String recommendation;
}
