package com.aadhaarkyc.application.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdminAuditLogResponse {

    /* =========================
       Audit Core
       ========================= */
    private String id;
    private String action;
    private String severity;
    private String description;

    /* =========================
       Resource Context
       ========================= */
    private String resourceType;
    private String resourceId;

    /* =========================
       KYC Context (Flattened)
       ========================= */
    private String kycApplicationId;
    private String kycReferenceId;

    /* =========================
       User Context (Flattened)
       ========================= */
    private String userId;
    private String userEmail;
    private String userFullName;

    /* =========================
       Request Metadata
       ========================= */
    private String performedBy;
    private String ipAddress;
    private String userAgent;
    private String correlationId;

    /* =========================
       Timestamp
       ========================= */
    private LocalDateTime createdAt;
}
