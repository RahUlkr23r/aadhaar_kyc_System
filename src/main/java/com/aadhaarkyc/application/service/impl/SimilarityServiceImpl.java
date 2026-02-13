package com.aadhaarkyc.application.service.impl;

import org.springframework.stereotype.Service;
import com.aadhaarkyc.application.service.SimilarityService;

@Service
public class SimilarityServiceImpl implements SimilarityService {
    
    // Standard threshold constants (configurable via properties)
    public static final double DEFAULT_THRESHOLD = 0.55;
    public static final double GOOD_MATCH_THRESHOLD = 0.65;
    public static final double EXCELLENT_MATCH_THRESHOLD = 0.75;
    
    @Override
    public double cosineSimilarity(float[] vectorA, float[] vectorB) {
        // ============ VALIDATION LAYER ============
        if (vectorA == null || vectorB == null) {
            throw new IllegalArgumentException("Face descriptors cannot be null");
        }
        
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException(
                String.format("Descriptor dimension mismatch: %d vs %d", 
                    vectorA.length, vectorB.length)
            );
        }
        
        if (vectorA.length == 0) {
            throw new IllegalArgumentException("Face descriptors cannot be empty");
        }
        
        // ============ COMPUTATION LAYER ============
        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;
        
        // Single pass loop - O(n) complexity
        for (int i = 0; i < vectorA.length; i++) {
            double a = vectorA[i];
            double b = vectorB[i];
            
            dotProduct += a * b;
            magnitudeA += a * a;
            magnitudeB += b * b;
        }
        
        // ============ NUMERICAL STABILITY ============
        if (magnitudeA == 0.0 || magnitudeB == 0.0) {
            return 0.0; // Zero vector means no face features
        }
        
        // Avoid floating point issues with very small magnitudes
        if (magnitudeA < 1e-12 || magnitudeB < 1e-12) {
            return 0.0;
        }
        
        // Final cosine similarity calculation
        return dotProduct / (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }
    
    @Override
    public double cosineSimilarityNormalized(float[] a, float[] b) {
        // Validation
        if (a == null || b == null || a.length != b.length || a.length == 0) {
            throw new IllegalArgumentException("Invalid normalized vectors");
        }
        
        // For normalized vectors, cosine similarity = dot product
        double dot = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        
        // Clip to handle floating point errors
        return Math.max(-1.0, Math.min(1.0, dot));
    }
    
    /**
     * Utility method to interpret similarity score
     */
    public static String interpretScore(double similarity) {
        if (similarity >= EXCELLENT_MATCH_THRESHOLD) {
            return "EXCELLENT_MATCH";
        } else if (similarity >= GOOD_MATCH_THRESHOLD) {
            return "GOOD_MATCH";
        } else if (similarity >= DEFAULT_THRESHOLD) {
            return "ACCEPTABLE_MATCH";
        } else if (similarity >= 0.40) {
            return "POOR_MATCH";
        } else {
            return "NO_MATCH";
        }
    }
}