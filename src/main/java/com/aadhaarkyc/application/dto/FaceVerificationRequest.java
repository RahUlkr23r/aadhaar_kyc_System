package com.aadhaarkyc.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceVerificationRequest {

    @NotNull
    private Boolean isLive;

    @NotNull
    private Boolean faceMatch;

    /**
     * Final combined confidence (0.0 – 1.0)
     */
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private BigDecimal confidence;

    @Min(0)
    private Integer blinkCount;

    /**
     * Face similarity score (0.0 – 1.0)
     */
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private BigDecimal similarityScore;
    
    /**
     * Liveness confidence score (0.0 – 1.0)
     */
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private BigDecimal livenessConfidence;  // ✅ ADDED

    private String deviceInfo;
    private String ipAddress;
    
    // Base64 encoded live photo
    private String livePhoto;
    
    // Validation helper
    public boolean isValid() {
        return isLive != null && 
               faceMatch != null && 
               confidence != null && 
               similarityScore != null && 
               livenessConfidence != null &&
               confidence.compareTo(BigDecimal.ZERO) >= 0 &&
               confidence.compareTo(BigDecimal.ONE) <= 1 &&
               similarityScore.compareTo(BigDecimal.ZERO) >= 0 &&
               similarityScore.compareTo(BigDecimal.ONE) <= 1 &&
               livenessConfidence.compareTo(BigDecimal.ZERO) >= 0 &&
               livenessConfidence.compareTo(BigDecimal.ONE) <= 1;
    }
}