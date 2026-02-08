package com.synapx.claims.model;

/**
 * Enum representing possible routing decisions for claims
 */
public enum RoutingDecision {
    FAST_TRACK("Fast-Track"),
    STANDARD_PROCESSING("Standard Processing"),
    MANUAL_REVIEW("Manual Review"),
    INVESTIGATION_QUEUE("Investigation Queue"),
    SPECIALIST_QUEUE("Specialist Queue");
    
    private final String displayName;
    
    RoutingDecision(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
