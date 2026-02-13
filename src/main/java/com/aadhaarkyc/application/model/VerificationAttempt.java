package com.aadhaarkyc.application.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "verification_attempts",
    indexes = {
        @Index(name = "idx_attempt_application", columnList = "application_id"),
        @Index(name = "idx_attempt_type", columnList = "type"),
        @Index(name = "idx_attempt_success", columnList = "successful"),
        @Index(name = "idx_attempt_created", columnList = "created_at"),
        @Index(name = "idx_attempt_request_id", columnList = "request_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationAttempt {

    /* =========================
       Primary Key
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       Relationship
       ========================= */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "application_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_attempt_application")
    )
    private AadhaarKycApplication kycApplication;

    /* =========================
       Verification Details
       ========================= */
    @Enumerated(EnumType.STRING)
    @Column(length = 40, nullable = false, updatable = false)
    private VerificationType type;

    @Column(name = "confidence_score", precision = 5, scale = 4)
    private BigDecimal confidenceScore;

    @Column(nullable = false, updatable = false)
    private Boolean successful;

    /* =========================
       Metadata (JSON)
       ========================= */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json", updatable = false)
    private Map<String, Object> metadata;

    /* =========================
       Timing
       ========================= */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /* =========================
       Security & Context
       ========================= */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "device_info", columnDefinition = "TEXT")
    private String deviceInfo;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "request_id", length = 50)
    private String requestId; // correlation id

    /* =========================
       Failure Info
       ========================= */
    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /* =========================
       Enum
       ========================= */
    public enum VerificationType {
        FACE_LIVENESS,
        // Face Liveness
        FACE_LIVENESS_BLINK,
        FACE_LIVENESS_HEAD_MOVEMENT,

        // Face Matching
        FACE_MATCHING,

        // Document & Aadhaar
        DOCUMENT_OCR,
        AADHAAR_VERIFICATION,

        // Manual / Assisted
        MANUAL_VERIFICATION,
        VIDEO_VERIFICATION
    }
}
