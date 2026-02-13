package com.aadhaarkyc.application.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String uploadImage(MultipartFile file, String folder, String publicId);

    String uploadVideo(MultipartFile file, String folder, String publicId);

    String uploadDocument(MultipartFile file, String folder, String publicId);

    // ✅ ADD THIS: Base64 image upload
    String uploadBase64Image(String base64Image, String folder, String publicId);

    boolean deleteFile(String publicId);

    String generateThumbnailUrl(String originalUrl, int width, int height);
}