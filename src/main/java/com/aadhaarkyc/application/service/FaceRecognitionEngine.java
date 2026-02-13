package com.aadhaarkyc.application.service;

import java.awt.image.BufferedImage;

/**
 * Server-side face recognition engine.
 * This runs ENTIRELY on the backend - no client trust needed.
 */
public interface FaceRecognitionEngine {
    
    /**
     * Extract face descriptor from image.
     * This is the CORE security function - runs on server.
     * 
     * @param image The image containing a face
     * @return 128 or 512 dimension float array representing face features
     * @throws FaceNotFoundException if no face detected
     * @throws MultipleFacesException if multiple faces detected
     */
    float[] extractDescriptor(BufferedImage image) 
        throws FaceNotFoundException, MultipleFacesException;
    
    /**
     * Detect if image contains a valid face.
     */
    boolean hasFace(BufferedImage image);
    
    /**
     * Get face detection confidence (0-1)
     */
    double getDetectionConfidence(BufferedImage image);
}

// Custom exceptions
class FaceNotFoundException extends Exception {}
class MultipleFacesException extends Exception {}