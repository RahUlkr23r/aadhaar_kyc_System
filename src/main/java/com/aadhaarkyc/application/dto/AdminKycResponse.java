package com.aadhaarkyc.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AdminKycResponse {

    /* ================= KYC ================= */
    private String kycId;
    private String referenceId;
    private String status;

    private String maskedAadhaar;
    private BigDecimal faceConfidence;

    private LocalDateTime submittedAt;
    private LocalDateTime verifiedAt;
    private String rejectionReason;

    /* ================= USER ================= */
    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String gender;
    private String role;
    private String userStatus;

    private LocalDateTime userCreatedAt;
    private LocalDateTime lastLogin;
}