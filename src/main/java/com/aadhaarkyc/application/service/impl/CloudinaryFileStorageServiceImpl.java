package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.service.FileStorageService;
import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryFileStorageServiceImpl implements FileStorageService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.folder:aadhaar_kyc}")
    private String baseFolder;

    /* =========================
       IMAGE UPLOAD
       ========================= */
    @Override
    public String uploadImage(MultipartFile file, String folder, String publicId) {
        return upload(file, folder, publicId, "image");
    }

    /* =========================
       VIDEO UPLOAD
       ========================= */
    @Override
    public String uploadVideo(MultipartFile file, String folder, String publicId) {
        return upload(file, folder, publicId, "video");
    }

    /* =========================
       DOCUMENT UPLOAD (PDF)
       ========================= */
    @Override
    public String uploadDocument(MultipartFile file, String folder, String publicId) {
        return upload(file, folder, publicId, "raw");
    }

    /* =========================
       BASE64 IMAGE UPLOAD
       ========================= */
    @Override
    public String uploadBase64Image(String base64Image, String folder, String publicId) {
        try {
            // Remove data URL prefix if present (e.g., "data:image/jpeg;base64,")
            String cleanBase64 = base64Image;
            if (base64Image.contains(",")) {
                cleanBase64 = base64Image.split(",")[1];
            }
            
            Map<?, ?> result = cloudinary.uploader().upload(
                    "data:image/jpeg;base64," + cleanBase64,
                    ObjectUtils.asMap(
                            "folder", baseFolder + "/" + folder,
                            "public_id", publicId,
                            "resource_type", "image",
                            "quality", "auto",
                            "fetch_format", "auto"
                    )
            );

            log.info("✅ Base64 image uploaded successfully: {}", publicId);
            return (String) result.get("secure_url");

        } catch (Exception e) {
            log.error("Failed to upload base64 image", e);
            throw new RuntimeException("Base64 image upload failed: " + e.getMessage(), e);
        }
    }

    /* =========================
       DELETE FILE
       ========================= */
    @Override
    public boolean deleteFile(String publicId) {
        try {
            Map<?, ?> result = cloudinary.uploader()
                    .destroy(publicId, ObjectUtils.emptyMap());
            return "ok".equals(result.get("result"));
        } catch (Exception e) {
            log.error("Cloudinary delete failed: {}", publicId, e);
            return false;
        }
    }

    /* =========================
       THUMBNAIL GENERATION
       ========================= */
    @Override
    public String generateThumbnailUrl(String originalUrl, int width, int height) {
        try {
            String publicId = extractPublicId(originalUrl);
            return cloudinary.url()
                    .transformation(new Transformation()
                            .width(width)
                            .height(height)
                            .crop("fill")
                            .gravity("auto")
                            .quality("auto"))
                    .generate(publicId);
        } catch (Exception e) {
            log.warn("Thumbnail generation failed", e);
            return originalUrl;
        }
    }

    /* =========================
       INTERNAL UPLOAD
       ========================= */
    private String upload(
            MultipartFile file,
            String folder,
            String publicId,
            String resourceType
    ) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", baseFolder + "/" + folder,
                            "public_id", publicId,
                            "resource_type", resourceType,
                            "quality", "auto",
                            "fetch_format", "auto"
                    )
            );

            return (String) result.get("secure_url");

        } catch (IOException e) {
            throw new RuntimeException("File upload failed", e);
        }
    }

    private String extractPublicId(String url) {
        String[] parts = url.split("/");
        String last = parts[parts.length - 1];
        return last.substring(0, last.lastIndexOf('.'));
    }
}