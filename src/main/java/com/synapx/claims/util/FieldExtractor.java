package com.synapx.claims.util;

import com.synapx.claims.model.ClaimData;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for extracting fields from document text using regex patterns
 */
@Component
public class FieldExtractor {
    
    /**
     * Extract all fields from document text
     */
    public ClaimData extractFields(String documentText) {
        ClaimData data = new ClaimData();

        // Policy Information
        data.setPolicyNumber(extractPolicyNumber(documentText));
        data.setPolicyholderName(extractPolicyholderName(documentText));
        data.setEffectiveDates(extractEffectiveDates(documentText));

        // Incident Information
        data.setDateOfLoss(extractDateOfLoss(documentText));
        data.setTimeOfLoss(extractTimeOfLoss(documentText));
        data.setLocationOfLoss(extractLocation(documentText));
        data.setDescriptionOfAccident(extractDescription(documentText));

        // Involved Parties
        data.setClaimantName(extractClaimantName(documentText));
        data.setDriverName(extractDriverName(documentText));
        data.setContactDetails(extractContactDetails(documentText));

        // Asset Details
        data.setAssetType(extractAssetType(documentText));
        data.setVehicleVin(extractVin(documentText));
        data.setVehicleMakeModel(extractVehicleInfo(documentText));
        data.setEstimatedDamage(extractEstimatedDamage(documentText));

        // Other Mandatory Fields
        data.setClaimType(extractClaimType(documentText));
        data.setAttachments(extractAttachments(documentText));
        data.setInitialEstimate(extractEstimatedDamage(documentText));

        return data;
    }
    
    private String extractPolicyNumber(String text) {
        String[] patterns = {
            "POLICY\\s+NUMBER[:\\s]+(\\S+)",
            "Policy\\s+#[:\\s]+(\\S+)",
            "Policy\\s+No\\.[:\\s]+(\\S+)"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractPolicyholderName(String text) {
        String[] patterns = {
            "NAME\\s+OF\\s+INSURED[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|DATE)",
            "INSURED[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|$)",
            "Policyholder[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|$)"
        };
        String name = applyPatterns(text, patterns);
        if (name != null) {
            name = name.trim().replaceAll("\\s+", " ");
            name = name.replaceAll("\\s+(MAILING|ADDRESS|DATE).*$", "");
        }
        return name;
    }
    
    private String extractEffectiveDates(String text) {
        String[] patterns = {
            "EFFECTIVE\\s+DATES?[:\\s]+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})",
            "Policy\\s+Period[:\\s]+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractDateOfLoss(String text) {
        String[] patterns = {
            "DATE\\s+OF\\s+LOSS[:\\s]+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})",
            "Loss\\s+Date[:\\s]+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})",
            "Incident\\s+Date[:\\s]+(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractTimeOfLoss(String text) {
        String[] patterns = {
            "TIME[:\\s]+(\\d{1,2}:\\d{2}\\s*(?:AM|PM|am|pm)?)",
            "(\\d{1,2}:\\d{2}\\s*(?:AM|PM))"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractLocation(String text) {
        String[] patterns = {
            "LOCATION\\s+OF\\s+LOSS[:\\s]*\\n?\\s*STREET[:\\s]+([^\\n]+)",
            "CITY,\\s*STATE,\\s*ZIP[:\\s]+([^\\n]+)",
            "Location[:\\s]+([^\\n]+(?:Street|Ave|Blvd|Road|Dr)[^\\n]*)"
        };
        String location = applyPatterns(text, patterns);
        if (location == null) {
            // Preserve original city-style fallback
            String[] cityPatterns = {"CITY,\\s*STATE,\\s*ZIP[:\\s]+([^\\n]+)"};
            location = applyPatterns(text, cityPatterns);
        }

        if (location == null) {
            // Additional fallback: try a single-line "LOCATION OF LOSS: <address>" pattern
            java.util.regex.Pattern fallback = java.util.regex.Pattern.compile(
                "LOCATION\\s+OF\\s+LOSS[:\\s]+([^\\n]+)",
                java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.MULTILINE
            );
            java.util.regex.Matcher m = fallback.matcher(text);
            if (m.find()) {
                location = m.group(1).trim();
            }
        }
        return location;
    }
    
    private String extractDescription(String text) {
        String[] patterns = {
            "DESCRIPTION\\s+OF\\s+ACCIDENT[:\\s]*\\n?\\s*([^\\n]+(?:\\n[^\\n]+){0,5})",
            "Accident\\s+Description[:\\s]*([^\\n]+(?:\\n[^\\n]+){0,3})"
        };
        String description = applyPatterns(text, patterns);
        if (description != null && description.length() > 500) {
            description = description.substring(0, 500);
        }
        return description;
    }
    
    private String extractClaimantName(String text) {
        String[] patterns = {
            "CLAIMANT[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|$)",
            "Claimant\\s+Name[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|$)"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractDriverName(String text) {
        String[] patterns = {
            "DRIVER'S\\s+NAME\\s+AND\\s+ADDRESS[:\\s]*\\n?\\s*([A-Za-z\\s,\\.]+?)(?:\\n|PHONE)",
            "Driver[:\\s]+([A-Za-z\\s,\\.]+?)(?:\\n|$)"
        };
        String name = applyPatterns(text, patterns);
        if (name != null) {
            name = name.trim().replaceAll("\\s+", " ");
            name = name.replaceAll("\\s+(PHONE|ADDRESS|AND).*$", "");
        }
        return name;
    }
    
    private Map<String, String> extractContactDetails(String text) {
        Map<String, String> contacts = new HashMap<>();
        
        // Extract phone
        Pattern phonePattern = Pattern.compile(
            "PHONE\\s+#[:\\s]*(?:HOME|BUS|CELL)?\\s*([0-9\\-\\(\\)\\s]{10,})",
            Pattern.CASE_INSENSITIVE
        );
        Matcher phoneMatcher = phonePattern.matcher(text);
        if (phoneMatcher.find()) {
            contacts.put("phone", phoneMatcher.group(1).trim());
        }
        
        // Extract email
        Pattern emailPattern = Pattern.compile(
            "E-MAIL\\s+ADDRESS[:\\s]*([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,})",
            Pattern.CASE_INSENSITIVE
        );
        Matcher emailMatcher = emailPattern.matcher(text);
        if (emailMatcher.find()) {
            contacts.put("email", emailMatcher.group(1).trim());
        }
        
        return contacts.isEmpty() ? null : contacts;
    }
    
    private String extractAssetType(String text) {
        if (text.toUpperCase().contains("AUTOMOBILE") || 
            text.toUpperCase().contains("VEHICLE")) {
            return "Automobile";
        }
        return null;
    }
    
    private String extractVin(String text) {
        String[] patterns = {
            "V\\.I\\.N\\.[:\\s]+([A-HJ-NPR-Z0-9]{17})",
            "VIN[:\\s]+([A-HJ-NPR-Z0-9]{17})"
        };
        return applyPatterns(text, patterns);
    }
    
    private String extractVehicleInfo(String text) {
        String[] patterns = {
            "YEAR[:\\s]*\\n?\\s*MAKE[:\\s]+([^\\n]+)",
            "(\\d{4})\\s+([A-Z][a-z]+)\\s+([A-Z][a-z]+)"
        };
        String info = applyPatterns(text, patterns);
        if (info != null) {
            info = info.trim().replaceAll("\\s+", " ");
        }
        return info;
    }
    
    private Double extractEstimatedDamage(String text) {
        String[] patterns = {
            "ESTIMATE\\s+AMOUNT[:\\s]*\\$?\\s*([\\d,]+\\.?\\d*)",
            "Estimated\\s+Damage[:\\s]*\\$?\\s*([\\d,]+\\.?\\d*)",
            "Damage\\s+Estimate[:\\s]*\\$?\\s*([\\d,]+\\.?\\d*)"
        };
        String amountStr = applyPatterns(text, patterns);
        if (amountStr != null) {
            try {
                return Double.parseDouble(amountStr.replace(",", ""));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    private String extractClaimType(String text) {
        String lowerText = text.toLowerCase();
        
        if (lowerText.contains("injury") || lowerText.contains("injured")) {
            return "injury";
        } else if (lowerText.contains("collision")) {
            return "collision";
        } else if (lowerText.contains("comprehensive")) {
            return "comprehensive";
        } else if (lowerText.contains("property damage") || lowerText.contains("property")) {
            return "property_damage";
        }
        return "automobile";
    }
    
    private String[] extractAttachments(String text) {
        java.util.List<String> attachments = new java.util.ArrayList<>();
        String lowerText = text.toLowerCase();
        
        if (lowerText.contains("photo") || lowerText.contains("image")) {
            attachments.add("photos");
        }
        if (lowerText.contains("police report")) {
            attachments.add("police_report");
        }
        if (lowerText.contains("estimate")) {
            attachments.add("estimate");
        }
        
        return attachments.isEmpty() ? null : attachments.toArray(new String[0]);
    }
    
    /**
     * Apply multiple regex patterns and return first match
     */
    private String applyPatterns(String text, String[] patterns) {
        for (String patternStr : patterns) {
            Pattern pattern = Pattern.compile(patternStr, 
                Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                String result = matcher.group(1).trim();
                if (!result.isEmpty()) {
                    return result;
                }
            }
        }
        return null;
    }
}
