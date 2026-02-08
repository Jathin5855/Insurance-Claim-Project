package com.synapx.claims.service;

import com.synapx.claims.model.ClaimData;
import com.synapx.claims.model.ClaimProcessingResult;
import com.synapx.claims.model.RoutingDecision;
import com.synapx.claims.util.DocumentExtractor;
import com.synapx.claims.util.FieldExtractor;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service for processing insurance claims
 * Extracts fields, validates data, and routes claims based on business rules
 */
@Service
public class ClaimsProcessingService {
    private static final Logger log = LoggerFactory.getLogger(ClaimsProcessingService.class);
    
    private static final double FAST_TRACK_THRESHOLD = 25000.0;
    
    private static final List<String> MANDATORY_FIELDS = Arrays.asList(
        "policyNumber",
        "policyholderName",
        "dateOfLoss",
        "locationOfLoss",
        "descriptionOfAccident",
        "claimType",
        "estimatedDamage"
    );
    
    private static final List<String> FRAUD_KEYWORDS = Arrays.asList(
        "fraud", "fraudulent", "inconsistent", "staged", "suspicious", "false"
    );
    
    private final DocumentExtractor documentExtractor;
    private final FieldExtractor fieldExtractor;
    
    public ClaimsProcessingService(DocumentExtractor documentExtractor, 
                                  FieldExtractor fieldExtractor) {
        this.documentExtractor = documentExtractor;
        this.fieldExtractor = fieldExtractor;
    }
    
    /**
     * Process a claim document end-to-end
     * 
     * @param filePath Path to the FNOL document
     * @return ClaimProcessingResult with extracted data and routing decision
     */
    public ClaimProcessingResult processDocument(String filePath) {
        log.info("Processing document: {}", filePath);
        
        try {
            // Step 1: Extract text from document
            String documentText = documentExtractor.extractText(filePath);
            
            if (documentText == null || documentText.trim().isEmpty()) {
                log.error("No text extracted from document");
                return ClaimProcessingResult.error("Failed to extract text from document");
            }
            
            // Step 2: Extract fields
            ClaimData claimData = fieldExtractor.extractFields(documentText);
            log.info("Extracted ClaimData: {}", claimData);
            
            // Step 3: Validate and identify missing fields
            List<String> missingFields = identifyMissingFields(claimData);
            
            // Step 4: Classify and route
            RoutingResult routingResult = classifyAndRoute(claimData, missingFields, documentText);
            
                // Step 5: Build and return result
                return new ClaimProcessingResult(
                    claimData,
                    missingFields,
                    routingResult.getRoute().getDisplayName(),
                    routingResult.getReasoning()
                );
                    
        } catch (IOException e) {
            log.error("Error processing document: {}", e.getMessage());
            return ClaimProcessingResult.error(e.getMessage());
        }
    }
    
    /**
     * Identify which mandatory fields are missing
     */
    private List<String> identifyMissingFields(ClaimData claimData) {
        List<String> missing = new ArrayList<>();
        
        if (claimData.getPolicyNumber() == null) missing.add("policy_number");
        if (claimData.getPolicyholderName() == null) missing.add("policyholder_name");
        if (claimData.getDateOfLoss() == null) missing.add("date_of_loss");
        if (claimData.getLocationOfLoss() == null) missing.add("location_of_loss");
        if (claimData.getDescriptionOfAccident() == null) missing.add("description_of_accident");
        if (claimData.getClaimType() == null) missing.add("claim_type");
        if (claimData.getEstimatedDamage() == null) missing.add("estimated_damage");
        
        return missing;
    }
    
    /**
     * Classify claim and determine routing based on business rules
     * Rules are checked in priority order
     */
    private RoutingResult classifyAndRoute(ClaimData claimData, 
                                          List<String> missingFields, 
                                          String documentText) {
        List<String> reasons = new ArrayList<>();
        
        // Rule 1: Check for missing mandatory fields (highest priority)
        if (!missingFields.isEmpty()) {
            reasons.add("Missing mandatory fields: " + String.join(", ", missingFields));
            return new RoutingResult(RoutingDecision.MANUAL_REVIEW, String.join("; ", reasons));
        }
        
        // Rule 2: Check for fraud indicators
        String description = claimData.getDescriptionOfAccident();
        if (description != null) {
            String lowerDescription = description.toLowerCase();
            List<String> foundKeywords = new ArrayList<>();
            
            for (String keyword : FRAUD_KEYWORDS) {
                if (lowerDescription.contains(keyword)) {
                    foundKeywords.add(keyword);
                }
            }
            
            if (!foundKeywords.isEmpty()) {
                reasons.add("Fraud indicators detected: " + String.join(", ", foundKeywords));
                return new RoutingResult(RoutingDecision.INVESTIGATION_QUEUE, String.join("; ", reasons));
            }
        }
        
        // Rule 3: Check for injury claims
        String claimType = claimData.getClaimType();
        if (claimType != null && claimType.toLowerCase().contains("injury")) {
            reasons.add("Claim involves personal injury requiring specialist review");
            return new RoutingResult(RoutingDecision.SPECIALIST_QUEUE, String.join("; ", reasons));
        }
        
        // Rule 4: Check estimated damage for fast-track
        Double estimatedDamage = claimData.getEstimatedDamage();
        if (estimatedDamage != null) {
            if (estimatedDamage < FAST_TRACK_THRESHOLD) {
                reasons.add(String.format(
                    "Estimated damage $%,.2f is below fast-track threshold of $%,.2f",
                    estimatedDamage, FAST_TRACK_THRESHOLD
                ));
                return new RoutingResult(RoutingDecision.FAST_TRACK, String.join("; ", reasons));
            } else {
                reasons.add(String.format(
                    "Estimated damage $%,.2f exceeds fast-track threshold",
                    estimatedDamage
                ));
                return new RoutingResult(RoutingDecision.STANDARD_PROCESSING, String.join("; ", reasons));
            }
        } else {
            reasons.add("Unable to determine estimated damage amount");
            return new RoutingResult(RoutingDecision.MANUAL_REVIEW, String.join("; ", reasons));
        }
    }
    
    /**
     * Inner class to hold routing decision and reasoning
     */
    private static class RoutingResult {
        private final RoutingDecision route;
        private final String reasoning;
        
        public RoutingResult(RoutingDecision route, String reasoning) {
            this.route = route;
            this.reasoning = reasoning;
        }
        
        public RoutingDecision getRoute() {
            return route;
        }
        
        public String getReasoning() {
            return reasoning;
        }
    }
}
