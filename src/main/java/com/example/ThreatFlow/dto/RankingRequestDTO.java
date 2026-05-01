package com.example.ThreatFlow.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Ranking API Request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingRequestDTO {

    @JsonProperty("indicator")
    private String indicator;

    @JsonProperty("type")
    private String type;

    @JsonProperty("source")
    private String source;

    @JsonProperty("description")
    private String description;
}
