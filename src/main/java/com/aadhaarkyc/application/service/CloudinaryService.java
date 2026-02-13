
package com.aadhaarkyc.application.service;

public interface CloudinaryService {

    /**
     * Upload base64 face image and return secure URL
     */
    String uploadFaceImage(String base64Image, String userId, String sessionId);
}
