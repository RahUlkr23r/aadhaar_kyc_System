package com.aadhaarkyc.application.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "audit_logs",
    indexes = {
        @Index(name = "idx_audit_application", columnList = "application_id"),
        @Index(name = "idx_audit_user", columnList = "user_id"),
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_severity", columnList = "severity"),
        @Index(name = "idx_audit_created", columnList = "created_at"),
        @Index(name = "idx_audit_correlation", columnList = "correlation_id")
    }
)
@Getter
@Setter(AccessLevel.NONE) // 🔒 Prevent updates
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    /* =========================
       Primary Key
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       Relationships
       ========================= */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "application_id",
        foreignKey = @ForeignKey(name = "fk_audit_application"),
        nullable = true
    )
    private AadhaarKycApplication kycApplication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        foreignKey = @ForeignKey(name = "fk_audit_user"),
        nullable = true
    )
    private User user;

    /* =========================
       Action Details
       ========================= */
    @Enumerated(EnumType.STRING)
    @Column(length = 60, nullable = false, updatable = false)
    private Action action;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false, updatable = false)
    private Severity severity;

    @Column(columnDefinition = "TEXT", updatable = false)
    private String description;

    /* =========================
       Change Tracking
       ========================= */
    @Column(name = "old_value", columnDefinition = "TEXT", updatable = false)
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT", updatable = false)
    private String newValue;

    /* =========================
       Resource Context
       ========================= */
    @Column(name = "resource_id", length = 100, updatable = false)
    private String resourceId;

    @Column(name = "resource_type", length = 50, updatable = false)
    private String resourceType;

    /* =========================
       Request Metadata
       ========================= */
    @Column(name = "performed_by", length = 100, nullable = false, updatable = false)
    private String performedBy;

    @Column(name = "ip_address", length = 45, updatable = false)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT", updatable = false)
    private String userAgent;

    @Column(name = "correlation_id", length = 50, updatable = false)
    private String correlationId;

    /* =========================
       Timestamp
       ========================= */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /* =========================
       Enums
       ========================= */
    public enum Action {

        // User Actions
        USER_REGISTERED,
        USER_LOGIN,
        USER_LOGOUT,
        USER_UPDATED,
        USER_DELETED,

        // KYC Actions
        KYC_CREATED,
        KYC_UPDATED,
        KYC_SUBMITTED,
        KYC_VERIFIED,
        KYC_REJECTED,
        KYC_CANCELLED,
AADHAAR_REJECTED,
AADHAAR_VERIFIED,
        // Document Actions
        DOCUMENT_UPLOADED,
        DOCUMENT_VERIFIED,
        DOCUMENT_REJECTED,
UIDAI_VERIFICATION_COMPLETED,
        // Face Verification
        FACE_VERIFICATION_STARTED,
        FACE_VERIFICATION_COMPLETED,
        FACE_VERIFICATION_FAILED,

        // Aadhaar Verification
        AADHAAR_VERIFICATION_INITIATED,
        AADHAAR_VERIFICATION_COMPLETED,
        AADHAAR_VERIFICATION_FAILED,
        QR_CODE_GENERATED,
        // ✅ ADDED: OTP Actions
        OTP_GENERATED,
        OTP_SENT,
        OTP_RESENT,
        OTP_VERIFIED,
        OTP_EXPIRED,
        OTP_BLOCKED,
        KYC_OTP_VERIFIED,        // ✅ ADD THIS
        KYC_OTP_VERIFICATION_FAILED, // ✅ ADD THIS
        OTP_SENDING_FAILED,

        // System & Security
        SYSTEM_ERROR,
        SECURITY_ALERT,
        CONFIGURATION_CHANGED
    }

    public enum Severity {
        INFO,
        WARN,
        ERROR,
        CRITICAL
    }
}