package com.aadhaarkyc.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DocumentUploadRequest {

    @NotNull(message = "Aadhaar front image is required")
    private MultipartFile aadhaarFront;

    @NotNull(message = "Aadhaar back image is required")
    private MultipartFile aadhaarBack;

    /**
     * AADHAAR (future-proof: PAN, PASSPORT, DL)
     */
    @NotNull(message = "Document type is required")
    private String documentType;

    private String deviceInfo;
    private String ipAddress;
}
