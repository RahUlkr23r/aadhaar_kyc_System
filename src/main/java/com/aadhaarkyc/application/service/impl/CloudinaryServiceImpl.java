package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.service.CloudinaryService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    @Override
    public String uploadFaceImage(String base64Image, String userId, String sessionId) {

        try {
            // Remove base64 header if present
            if (base64Image.contains(",")) {
                base64Image = base64Image.split(",")[1];
            }

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    "data:image/jpeg;base64," + base64Image,
                    ObjectUtils.asMap(
                            "folder", "aadhaar_kyc/face/" + userId,
                            "public_id", sessionId,
                            "resource_type", "image",
                            "overwrite", true
                    )
            );

            return (String) uploadResult.get("secure_url");

        } catch (Exception e) {
            log.error("Cloudinary upload failed", e);
            throw new RuntimeException("Face image upload failed");
        }
    }
}
