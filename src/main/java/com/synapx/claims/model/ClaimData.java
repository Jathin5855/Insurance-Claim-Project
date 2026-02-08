package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Represents extracted data from a claim document
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClaimData {
    
    // Policy Information
    private String policyNumber;
    private String policyholderName;
    private String effectiveDates;
    
    // Incident Information
    private String dateOfLoss;
    private String timeOfLoss;
    private String locationOfLoss;
    private String descriptionOfAccident;
    
    // Involved Parties
    private String claimantName;
    private String driverName;
    private Map<String, String> contactDetails;
    
    // Asset Details
    private String assetType;
    private String vehicleVin;
    private String vehicleMakeModel;
    private Double estimatedDamage;
    
    // Other Mandatory Fields
    private String claimType;
    private String[] attachments;
    private Double initialEstimate;
}
