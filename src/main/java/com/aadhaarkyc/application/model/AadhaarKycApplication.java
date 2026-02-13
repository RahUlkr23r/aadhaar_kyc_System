package com.aadhaarkyc.application.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "aadhaar_kyc_applications",
    indexes = {
        @Index(name = "idx_kyc_user_id", columnList = "user_id"),
        @Index(name = "idx_kyc_status", columnList = "status"),
        @Index(name = "idx_kyc_created_at", columnList = "created_at"),
        @Index(name = "idx_kyc_reference_id", columnList = "reference_id"),
        @Index(name = "idx_kyc_aadhaar_hash", columnList = "aadhaar_number_hash"),
        @Index(name = "idx_kyc_submitted_at", columnList = "submitted_at"), // ✅ ADDED
        @Index(name = "idx_kyc_verified_at", columnList = "verified_at")    // ✅ ADDED
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AadhaarKycApplication {

    /* =========================
       Primary Key
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       User Relationship
       ========================= */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_kyc_user")
    )
    private User user;

    /* =========================
       Status
       ========================= */
    @Enumerated(EnumType.STRING)
    @Column(length = 40, nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    /* =========================
       Aadhaar Details (SECURE)
       ========================= */
    @Column(name = "aadhaar_number_hash", length = 64, unique = true)
    private String aadhaarNumberHash;   // 🔒 SHA-256 / HMAC hash

    @Column(name = "aadhaar_last4", length = 4)
    private String aadhaarLast4;        // ✅ safe display

    @Column(name = "aadhaar_name", length = 100)
    private String aadhaarName;

    @Column(name = "aadhaar_dob")
    private LocalDate aadhaarDob;

    @Column(name = "aadhaar_gender", length = 10)
    private String aadhaarGender;

    @Column(name = "aadhaar_address", columnDefinition = "TEXT")
    private String aadhaarAddress;

    @Column(name = "aadhaar_photo_url", columnDefinition = "TEXT")
    private String aadhaarPhotoUrl;

    /* =========================
       Uploaded Documents
       ========================= */
    @Column(name = "document_front_url", columnDefinition = "TEXT")
    private String documentFrontUrl;

    @Column(name = "document_back_url", columnDefinition = "TEXT")
    private String documentBackUrl;

    @Column(name = "live_photo_url", columnDefinition = "TEXT")
    private String livePhotoUrl;

    /* =========================
       Face Verification - ENHANCED
       ========================= */
    @Column(name = "face_verification_confidence", precision = 5, scale = 4)
    private BigDecimal faceVerificationConfidence;
    
    @Column(name = "liveness_confidence", precision = 5, scale = 4) // ✅ ADDED
    private BigDecimal livenessConfidence;
    
    @Column(name = "similarity_score", precision = 5, scale = 4)    // ✅ ADDED
    private BigDecimal similarityScore;
    
    @Column(name = "blink_count")                                   // ✅ ADDED
    private Integer blinkCount;
    
    @Column(name = "last_failure_reason", columnDefinition = "TEXT") // ✅ ADDED
    private String lastFailureReason;

    @Column(name = "verification_method", length = 30)
    private String verificationMethod; // BROWSER_AI, OTP, QR, etc.

    /* =========================
       Verification Metadata
       ========================= */
    @Column(name = "reference_id", length = 50, unique = true)
    private String referenceId;

    @Column(name = "qr_code_url", columnDefinition = "TEXT")
    private String qrCodeUrl;

    @Column(name = "uidai_reference_id", length = 100)             // ✅ ADDED
    private String uidaiReferenceId;

    @Column(name = "verified_by", length = 100)
    private String verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    /* =========================
       Review & Rejection
       ========================= */
    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    /* =========================
       Retry & Attempts
       ========================= */
    @Builder.Default
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "last_verification_attempt")
    private LocalDateTime lastVerificationAttempt;

    /* =========================
       Lifecycle Timestamps
       ========================= */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /* =========================
       Risk & Source
       ========================= */
    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "source", length = 20)
    private String source; // WEB, MOBILE, ADMIN

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "device_id", length = 100)
    private String deviceId;

    /* =========================
       Relationships
       ========================= */
    @OneToMany(mappedBy = "kycApplication", cascade = CascadeType.PERSIST)
    @Builder.Default
    private List<VerificationAttempt> verificationAttempts = new ArrayList<>();

    @OneToMany(mappedBy = "kycApplication", cascade = CascadeType.PERSIST)
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();

    /* =========================
       SAFE DOMAIN HELPERS
       ========================= */

    /** ❌ Never expose raw Aadhaar */
    @Deprecated
    public String getAadhaarNumber() {
        throw new UnsupportedOperationException(
            "Raw Aadhaar number is not stored for security reasons"
        );
    }
    
    /** ✅ For verification only */
    public boolean hasAadhaar() {
        return aadhaarNumberHash != null;
    }

    /** ✅ For display only */
    public String getMaskedAadhaar() {
        return aadhaarLast4 == null
                ? "XXXX-XXXX-XXXX"
                : "XXXX-XXXX-" + aadhaarLast4;
    }
    
    /** ✅ Check if KYC is active */
    public boolean isActive() {
        return status == ApplicationStatus.DRAFT 
                || status == ApplicationStatus.DOCUMENT_VERIFICATION_PENDING
                || status == ApplicationStatus.FACE_VERIFICATION_PENDING
                || status == ApplicationStatus.FACE_VERIFICATION_FAILED
                || status == ApplicationStatus.AADHAAR_VERIFICATION_PENDING
                || status == ApplicationStatus.SUBMITTED
                || status == ApplicationStatus.UNDER_REVIEW
                || status == ApplicationStatus.OTP_SENDING_FAILED
                || status == ApplicationStatus.MANUAL_REVIEW;
    }
    
    /** ✅ Check if KYC is in final state */
    public boolean isFinalState() {
        return status == ApplicationStatus.VERIFIED 
                || status == ApplicationStatus.REJECTED
                || status == ApplicationStatus.EXPIRED
                || status == ApplicationStatus.CANCELLED;
    }
    
    /** ✅ Check if face verification can be retried */
    public boolean canRetryFaceVerification() {
        return (status == ApplicationStatus.DOCUMENT_VERIFICATION_PENDING 
                || status == ApplicationStatus.FACE_VERIFICATION_FAILED)
                && retryCount < 3 // Max attempts
                && (lastVerificationAttempt == null 
                    || lastVerificationAttempt.plusMinutes(30).isBefore(LocalDateTime.now()));
    }
    
    /** ✅ Check if OTP can be sent */
    public boolean canSendOtp() {
        return status == ApplicationStatus.AADHAAR_VERIFICATION_PENDING
                && user != null 
                && user.getPhone() != null
                && !user.getPhone().isEmpty();
    }

    /* =========================
       Status Enum (UPDATED ORDER)
       ========================= */
    public enum ApplicationStatus {
        DRAFT,
        DOCUMENT_VERIFICATION_PENDING,
        FACE_VERIFICATION_PENDING,
        FACE_VERIFICATION_FAILED,
        AADHAAR_VERIFICATION_PENDING,
        SUBMITTED,
        OTP_SENDING_FAILED,
        UNDER_REVIEW,
        MANUAL_REVIEW,
        VERIFIED,
        REJECTED,
        EXPIRED,
        CANCELLED,
        VERIFICATION_ERROR  // ✅ ADDED: For UIDAI verification errors
    }
}