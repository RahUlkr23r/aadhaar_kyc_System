package com.aadhaarkyc.application.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AadhaarVerificationResult {

    private boolean verified;

    // Demographic matching
    private double nameMatchScore;   // 0.0 – 1.0
    private boolean dobMatch;
    private boolean genderMatch;

    // Metadata
    private String referenceId;
    private String failureReason;
}
