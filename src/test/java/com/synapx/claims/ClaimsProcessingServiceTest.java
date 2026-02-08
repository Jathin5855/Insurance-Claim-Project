package com.synapx.claims;

import com.synapx.claims.model.ClaimProcessingResult;
import com.synapx.claims.service.ClaimsProcessingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for Claims Processing Service
 */
@SpringBootTest
class ClaimsProcessingServiceTest {
    
    @Autowired
    private ClaimsProcessingService claimsProcessingService;
    
    @Test
    void testBasicFieldExtraction() throws IOException {
        // Create sample document
        String sampleDoc = createSampleDocument(
            "AUTO-123456-789",
            "John Smith",
            "12/15/2023",
            "123 Main St",
            "Rear-ended at red light",
            3500.0
        );
        
        Path tempFile = Files.createTempFile("claim_test", ".txt");
        Files.writeString(tempFile, sampleDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertNotNull(result);
        assertNotNull(result.getExtractedFields());
        assertEquals("AUTO-123456-789", result.getExtractedFields().getPolicyNumber());
        assertEquals("John Smith", result.getExtractedFields().getPolicyholderName());
        
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    void testFastTrackRouting() throws IOException {
        String sampleDoc = createSampleDocument(
            "AUTO-001",
            "Jane Doe",
            "01/10/2024",
            "456 Oak Ave",
            "Minor fender bender",
            5000.0
        );
        
        Path tempFile = Files.createTempFile("claim_fast", ".txt");
        Files.writeString(tempFile, sampleDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertEquals("Fast-Track", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("below fast-track threshold"));
        
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    void testStandardProcessingRouting() throws IOException {
        String sampleDoc = createSampleDocument(
            "AUTO-002",
            "Bob Johnson",
            "01/15/2024",
            "789 Elm St",
            "Significant collision damage",
            45000.0
        );
        
        Path tempFile = Files.createTempFile("claim_standard", ".txt");
        Files.writeString(tempFile, sampleDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertEquals("Standard Processing", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("exceeds fast-track threshold"));
        
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    void testFraudDetection() throws IOException {
        String sampleDoc = createSampleDocument(
            "AUTO-003",
            "Suspicious Person",
            "01/20/2024",
            "Remote Location",
            "The accident seems staged and inconsistent with damage",
            8000.0
        );
        
        Path tempFile = Files.createTempFile("claim_fraud", ".txt");
        Files.writeString(tempFile, sampleDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertEquals("Investigation Queue", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("Fraud indicators detected"));
        
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    void testInjuryClaimRouting() throws IOException {
        String sampleDoc = """
            AUTOMOBILE LOSS NOTICE
            POLICY NUMBER: AUTO-004
            NAME OF INSURED: Alice Williams
            DATE OF LOSS: 01/25/2024
            LOCATION OF LOSS: 100 Main Street
            DESCRIPTION OF ACCIDENT: Collision with injury to driver
            ESTIMATE AMOUNT: $7,500.00
            Claim Type: injury
            """;
        
        Path tempFile = Files.createTempFile("claim_injury", ".txt");
        Files.writeString(tempFile, sampleDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertEquals("Specialist Queue", result.getRecommendedRoute());
        assertTrue(result.getReasoning().contains("personal injury"));
        
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    void testMissingFieldsDetection() throws IOException {
        String incompleteDoc = """
            AUTOMOBILE LOSS NOTICE
            POLICY NUMBER: AUTO-999
            NAME OF INSURED: Test User
            """;
        
        Path tempFile = Files.createTempFile("claim_incomplete", ".txt");
        Files.writeString(tempFile, incompleteDoc);
        
        ClaimProcessingResult result = claimsProcessingService
                .processDocument(tempFile.toString());
        
        assertEquals("Manual Review", result.getRecommendedRoute());
        assertFalse(result.getMissingFields().isEmpty());
        assertTrue(result.getReasoning().contains("Missing mandatory fields"));
        
        Files.deleteIfExists(tempFile);
    }
    
    private String createSampleDocument(String policyNumber, String name, 
                                       String date, String location, 
                                       String description, double damage) {
        return String.format("""
            AUTOMOBILE LOSS NOTICE
            
            POLICY NUMBER: %s
            NAME OF INSURED: %s
            DATE OF LOSS: %s
            LOCATION OF LOSS: %s
            DESCRIPTION OF ACCIDENT: %s
            ESTIMATE AMOUNT: $%.2f
            
            INSURED VEHICLE
            YEAR: 2020
            MAKE: Toyota
            MODEL: Camry
            V.I.N.: 1HGBH41JXMN109186
            """, policyNumber, name, date, location, description, damage);
    }
}
