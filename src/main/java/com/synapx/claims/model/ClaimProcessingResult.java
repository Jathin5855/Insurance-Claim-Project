package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents the result of processing a claim document
 * Matches the required JSON output format
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClaimProcessingResult {
    
    private ClaimData extractedFields;
    private List<String> missingFields;
    private String recommendedRoute;
    private String reasoning;
    
    /**
     * Factory method for creating error results
     */
    public static ClaimProcessingResult error(String message) {
        return ClaimProcessingResult.builder()
                .recommendedRoute("Manual Review")
                .reasoning("Error processing document: " + message)
                .build();
    }
}
