package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Represents the result of processing a claim document
 * Matches the required JSON output format
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClaimProcessingResult {

    private ClaimData extractedFields;
    private List<String> missingFields;
    private String recommendedRoute;
    private String reasoning;

    public ClaimProcessingResult() {}

    public ClaimProcessingResult(ClaimData extractedFields, List<String> missingFields,
                                 String recommendedRoute, String reasoning) {
        this.extractedFields = extractedFields;
        this.missingFields = missingFields;
        this.recommendedRoute = recommendedRoute;
        this.reasoning = reasoning;
    }

    public ClaimData getExtractedFields() { return extractedFields; }
    public void setExtractedFields(ClaimData extractedFields) { this.extractedFields = extractedFields; }

    public List<String> getMissingFields() { return missingFields; }
    public void setMissingFields(List<String> missingFields) { this.missingFields = missingFields; }

    public String getRecommendedRoute() { return recommendedRoute; }
    public void setRecommendedRoute(String recommendedRoute) { this.recommendedRoute = recommendedRoute; }

    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public static ClaimProcessingResult error(String message) {
        return new ClaimProcessingResult(null, null, "Manual Review",
                "Error processing document: " + message);
    }
}
