package com.aadhaarkyc.application.service;

/**
 * Service for computing similarity between face descriptors.
 * Face descriptors are high-dimensional vectors (128-512 dimensions)
 * that represent unique facial features.
 */
public interface SimilarityService {
    
    /**
     * Computes cosine similarity between two face descriptor vectors.
     * 
     * @param descriptor1 First face descriptor (from Aadhaar)
     * @param descriptor2 Second face descriptor (from live capture)
     * @return Similarity score between -1.0 and 1.0
     *         - 1.0 = identical faces
     *         - 0.0 = orthogonal (completely different)
     *         - -1.0 = opposite faces (rare in face recognition)
     * @throws IllegalArgumentException if vectors are null, empty, or length mismatch
     */
    double cosineSimilarity(float[] descriptor1, float[] descriptor2);
    
    /**
     * Optimized version for pre-normalized vectors.
     * Use this when descriptors are already L2-normalized (magnitude = 1).
     * This is 2-3x faster than standard cosine similarity.
     * 
     * @param normalized1 Pre-normalized descriptor (||v|| = 1)
     * @param normalized2 Pre-normalized descriptor (||v|| = 1)
     * @return Cosine similarity (same as dot product)
     */
    double cosineSimilarityNormalized(float[] normalized1, float[] normalized2);
}