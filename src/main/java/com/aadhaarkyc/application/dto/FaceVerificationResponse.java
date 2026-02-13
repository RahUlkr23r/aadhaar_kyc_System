package com.aadhaarkyc.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FaceVerificationResponse {

    /* ================= RESULT ================= */
    private boolean success;
    private String status; // PASSED | FAILED

    /**
     * Final backend-accepted confidence (0.0–1.0)
     */
    private BigDecimal confidence;

    private String method; // BROWSER_AI
    private String message;

    /* ================= SESSION ================= */
    private String verificationId;
    private String sessionId;
    private String applicationReferenceId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    /* ================= LIVENESS ================= */
    private Boolean isLive;
    private Integer blinkCount;
    
    // ✅ ADDED: Liveness confidence score
    private BigDecimal livenessConfidence;
    
    @Builder.Default
    private Integer minBlinksRequired = 2;

    /* ================= FACE MATCH ================= */
    private Boolean faceMatch;

    /**
     * Raw similarity score (0.0–1.0)
     */
    private BigDecimal similarityScore;

    /* ================= ATTEMPTS ================= */
    private Integer retryCount;
    private Integer maxRetries;
    private Integer remainingAttempts;
    private Boolean requiresRetry;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime nextRetryAt;

    private String retryReason;

    /* ================= APPLICATION ================= */
    private String applicationStatus;
    private String nextAction; // SUBMIT_KYC | RETRY_FACE | PROCEED_TO_OTP

    /* ================= AUDIT ================= */
    private String deviceInfo;
    private String ipAddress;

    /* ================= DEBUG (OPTIONAL) ================= */
    private Map<String, Object> analysisDetails;
    
    /* ================= OTP INFO (FOR AUTO OTP) ================= */
    private Boolean otpSent;           // ✅ ADDED: Indicates if OTP was sent
    private String maskedPhone;        // ✅ ADDED: Masked phone number for display
    
    // ✅ ADDED: Constructor methods for easy creation
    public static FaceVerificationResponse successWithOtp(
            BigDecimal confidence, 
            String message,
            String maskedPhone) {
        return FaceVerificationResponse.builder()
                .success(true)
                .status("PASSED")
                .confidence(confidence)
                .method("BROWSER_AI")
                .message(message)
                .otpSent(true)
                .maskedPhone(maskedPhone)
                .nextAction("PROCEED_TO_OTP")
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static FaceVerificationResponse success(
            BigDecimal confidence, 
            String message) {
        return FaceVerificationResponse.builder()
                .success(true)
                .status("PASSED")
                .confidence(confidence)
                .method("BROWSER_AI")
                .message(message)
                .nextAction("SUBMIT_KYC")
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static FaceVerificationResponse failure(String message) {
        return FaceVerificationResponse.builder()
                .success(false)
                .status("FAILED")
                .confidence(BigDecimal.ZERO)
                .method("BROWSER_AI")
                .message(message)
                .nextAction("RETRY_FACE")
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static FaceVerificationResponse successWithDetails(
            BigDecimal confidence, 
            String message,
            Map<String, Object> details) {
        return FaceVerificationResponse.builder()
                .success(true)
                .status("PASSED")
                .confidence(confidence)
                .method("BROWSER_AI")
                .message(message)
                .analysisDetails(details)
                .nextAction("SUBMIT_KYC")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public boolean canRetry() {
        return Boolean.TRUE.equals(requiresRetry)
                && remainingAttempts != null
                && remainingAttempts > 0
                && (nextRetryAt == null || LocalDateTime.now().isAfter(nextRetryAt));
    }
}