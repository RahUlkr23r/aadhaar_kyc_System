package com.aadhaarkyc.application.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class AadhaarKycResponse {

    /* ================= IDs ================= */
    private String kycId;
    private String referenceId;

    /* ================= STATUS ================= */
    private String status;

    /* ================= AADHAAR (SAFE) ================= */
    private String maskedAadhaar;
    private String aadhaarName;
    private LocalDate aadhaarDob;
    private String aadhaarGender;
    private String aadhaarAddress;

    /* ================= DOCUMENTS ================= */
    private String documentFrontUrl;
    private String documentBackUrl;
    private String livePhotoUrl;

    /* ================= FACE VERIFICATION ================= */
    private BigDecimal faceVerificationConfidence;
    private BigDecimal livenessConfidence;     // ✅ ADDED
    private BigDecimal similarityScore;        // ✅ ADDED

    /* ================= QR & REVIEW ================= */
    private String qrCodeUrl;
    private String rejectionReason;

    /* ================= TIMESTAMPS ================= */
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime verifiedAt;
    private LocalDateTime expiresAt;           // ✅ ADDED (optional)
}