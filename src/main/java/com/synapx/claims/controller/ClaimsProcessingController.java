package com.synapx.claims.controller;

import com.synapx.claims.model.ClaimProcessingResult;
import com.synapx.claims.service.ClaimsProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * REST Controller for Claims Processing API
 */
@RestController
@RequestMapping("/api/claims")
public class ClaimsProcessingController {
    private static final Logger log = LoggerFactory.getLogger(ClaimsProcessingController.class);
    
    private final ClaimsProcessingService claimsProcessingService;
    
    public ClaimsProcessingController(ClaimsProcessingService claimsProcessingService) {
        this.claimsProcessingService = claimsProcessingService;
    }
    
    /**
     * Process a claim document uploaded as multipart file
     * 
     * POST /api/claims/process
     * 
     * @param file The FNOL document (PDF or TXT)
     * @return ClaimProcessingResult with extracted data and routing decision
     */
    @PostMapping(value = "/process", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClaimProcessingResult> processUploadedClaim(
            @RequestParam("file") MultipartFile file) {
        
        log.info("Received file upload: {}", file.getOriginalFilename());
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ClaimProcessingResult.error("No file provided"));
        }
        
        try {
            // Save uploaded file temporarily
            Path tempDir = Files.createTempDirectory("claims");
            Path tempFile = tempDir.resolve(file.getOriginalFilename());
            file.transferTo(tempFile.toFile());
            
            // Process the document
            ClaimProcessingResult result = claimsProcessingService
                    .processDocument(tempFile.toString());
            
            // Clean up temp file
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(tempDir);
            
            return ResponseEntity.ok(result);
            
        } catch (IOException e) {
            log.error("Error processing uploaded file: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ClaimProcessingResult.error(e.getMessage()));
        }
    }
    
    /**
     * Process a claim document from file path (for testing/internal use)
     * 
     * POST /api/claims/process-path
     * 
     * @param filePath Path to the document on server
     * @return ClaimProcessingResult
     */
    @PostMapping("/process-path")
    public ResponseEntity<ClaimProcessingResult> processClaimByPath(
            @RequestParam String filePath) {
        
        log.info("Processing file at path: {}", filePath);
        
        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.badRequest()
                    .body(ClaimProcessingResult.error("File not found: " + filePath));
        }
        
        ClaimProcessingResult result = claimsProcessingService.processDocument(filePath);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Health check endpoint
     * 
     * GET /api/claims/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Claims Processing Service is running");
    }
}
