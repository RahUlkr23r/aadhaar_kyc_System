package com.aadhaarkyc.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AadhaarKycClientDto {
       
    /* ================= IDENTIFIERS ================= */
    private String kycId;
    private String referenceId;

    /* ================= FACE INPUT ================= */
    /**
     * Aadhaar photo URL used by Browser AI
     * (cropped from Aadhaar doc or QR)
     */
    private String aadhaarPhotoUrl;

    /* ================= APPLICATION STATE ================= */
    private String applicationStatus;

    /* ================= AI THRESHOLDS ================= */
    /**
     * Confidence values are normalized (0.0 – 1.0)
     */
    private BigDecimal minFaceMatchConfidence;
    private BigDecimal minLivenessConfidence;
    private BigDecimal minOverallConfidence; // ✅ ADDED THIS FIELD

    /* ================= RETRIES ================= */
    private Integer maxAttempts;
    private Integer retryCount;
    private Integer remainingAttempts;

    /* ================= TIME / LOCK ================= */
    private Long serverTime;
    private LocalDateTime cooldownUntil; // ✅ ADDED
    private Integer cooldownMinutes;     // ✅ ADDED

    /* ================= FEATURE FLAGS ================= */
    private Boolean faceVerificationAllowed;
    private Boolean isInCooldown;        // ✅ ADDED
    private String verificationMethod; // BROWSER_AI
    
    // ✅ For debugging/frontend guidance
    private String nextAction; // "START_VERIFICATION", "RETRY_FACE", "PROCEED_TO_OTP"
    private String guidanceMessage; // User-friendly message
}