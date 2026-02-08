package com.synapx.claims.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Utility class for extracting text from documents
 */
@Component
public class DocumentExtractor {
    
    /**
     * Extract text from a document (PDF or TXT)
     * 
     * @param filePath Path to the document
     * @return Extracted text content
     * @throws IOException if file cannot be read
     */
    public String extractText(String filePath) throws IOException {
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }
        
        String fileName = file.getName().toLowerCase();
        
        if (fileName.endsWith(".pdf")) {
            return extractFromPdf(file);
        } else if (fileName.endsWith(".txt")) {
            return extractFromText(file);
        } else {
            throw new IllegalArgumentException("Unsupported file format: " + fileName);
        }
    }
    
    /**
     * Extract text from PDF using Apache PDFBox
     */
    private String extractFromPdf(File file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    
    /**
     * Extract text from plain text file
     */
    private String extractFromText(File file) throws IOException {
        return Files.readString(file.toPath());
    }
}
