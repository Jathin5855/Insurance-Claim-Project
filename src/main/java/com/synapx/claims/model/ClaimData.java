package com.synapx.claims.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Represents extracted data from a claim document
 */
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

    public ClaimData() {}

    public ClaimData(String policyNumber, String policyholderName, String effectiveDates,
                     String dateOfLoss, String timeOfLoss, String locationOfLoss,
                     String descriptionOfAccident, String claimantName, String driverName,
                     Map<String, String> contactDetails, String assetType, String vehicleVin,
                     String vehicleMakeModel, Double estimatedDamage, String claimType,
                     String[] attachments, Double initialEstimate) {
        this.policyNumber = policyNumber;
        this.policyholderName = policyholderName;
        this.effectiveDates = effectiveDates;
        this.dateOfLoss = dateOfLoss;
        this.timeOfLoss = timeOfLoss;
        this.locationOfLoss = locationOfLoss;
        this.descriptionOfAccident = descriptionOfAccident;
        this.claimantName = claimantName;
        this.driverName = driverName;
        this.contactDetails = contactDetails;
        this.assetType = assetType;
        this.vehicleVin = vehicleVin;
        this.vehicleMakeModel = vehicleMakeModel;
        this.estimatedDamage = estimatedDamage;
        this.claimType = claimType;
        this.attachments = attachments;
        this.initialEstimate = initialEstimate;
    }

    // Getters and setters
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getPolicyholderName() { return policyholderName; }
    public void setPolicyholderName(String policyholderName) { this.policyholderName = policyholderName; }

    public String getEffectiveDates() { return effectiveDates; }
    public void setEffectiveDates(String effectiveDates) { this.effectiveDates = effectiveDates; }

    public String getDateOfLoss() { return dateOfLoss; }
    public void setDateOfLoss(String dateOfLoss) { this.dateOfLoss = dateOfLoss; }

    public String getTimeOfLoss() { return timeOfLoss; }
    public void setTimeOfLoss(String timeOfLoss) { this.timeOfLoss = timeOfLoss; }

    public String getLocationOfLoss() { return locationOfLoss; }
    public void setLocationOfLoss(String locationOfLoss) { this.locationOfLoss = locationOfLoss; }

    public String getDescriptionOfAccident() { return descriptionOfAccident; }
    public void setDescriptionOfAccident(String descriptionOfAccident) { this.descriptionOfAccident = descriptionOfAccident; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public Map<String, String> getContactDetails() { return contactDetails; }
    public void setContactDetails(Map<String, String> contactDetails) { this.contactDetails = contactDetails; }

    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }

    public String getVehicleVin() { return vehicleVin; }
    public void setVehicleVin(String vehicleVin) { this.vehicleVin = vehicleVin; }

    public String getVehicleMakeModel() { return vehicleMakeModel; }
    public void setVehicleMakeModel(String vehicleMakeModel) { this.vehicleMakeModel = vehicleMakeModel; }

    public Double getEstimatedDamage() { return estimatedDamage; }
    public void setEstimatedDamage(Double estimatedDamage) { this.estimatedDamage = estimatedDamage; }

    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }

    public String[] getAttachments() { return attachments; }
    public void setAttachments(String[] attachments) { this.attachments = attachments; }

    public Double getInitialEstimate() { return initialEstimate; }
    public void setInitialEstimate(Double initialEstimate) { this.initialEstimate = initialEstimate; }

    @Override
    public String toString() {
        return "ClaimData{" +
                "policyNumber='" + policyNumber + '\'' +
                ", policyholderName='" + policyholderName + '\'' +
                ", effectiveDates='" + effectiveDates + '\'' +
                ", dateOfLoss='" + dateOfLoss + '\'' +
                ", timeOfLoss='" + timeOfLoss + '\'' +
                ", locationOfLoss='" + locationOfLoss + '\'' +
                ", descriptionOfAccident='" + descriptionOfAccident + '\'' +
                ", claimantName='" + claimantName + '\'' +
                ", driverName='" + driverName + '\'' +
                ", contactDetails=" + contactDetails +
                ", assetType='" + assetType + '\'' +
                ", vehicleVin='" + vehicleVin + '\'' +
                ", vehicleMakeModel='" + vehicleMakeModel + '\'' +
                ", estimatedDamage=" + estimatedDamage +
                ", claimType='" + claimType + '\'' +
                ", attachments=" + java.util.Arrays.toString(attachments) +
                ", initialEstimate=" + initialEstimate +
                '}';
    }
}
