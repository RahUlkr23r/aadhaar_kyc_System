package com.aadhaarkyc.application.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(
        name = "otps",
        indexes = {
                @Index(name = "idx_otp_user", columnList = "user_id"),
                @Index(name = "idx_otp_identifier", columnList = "identifier"),
                @Index(name = "idx_otp_type", columnList = "type"),
                @Index(name = "idx_otp_status", columnList = "status"),
                @Index(name = "idx_otp_expiry", columnList = "expires_at"),
                @Index(name = "idx_otp_used", columnList = "used"),
                @Index(name = "idx_otp_hash", columnList = "otp_hash"),
                @Index(
                        name = "idx_otp_identifier_type_status",
                        columnList = "identifier, type, status"
                )
        }
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Otp {

    /* =========================
       Primary Key
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       Optimistic Locking
       ========================= */
    @Version
    private Long version;

    /* =========================
       User Relationship
       ========================= */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_otp_user")
    )
    private User user;

    /* =========================
       OTP Core (IMMUTABLE)
       ========================= */
    @Column(name = "otp_hash", length = 64, nullable = false, updatable = false)
    private String otpHash;

    @Column(nullable = false, length = 50, updatable = false)
    private String identifier;

    /* =========================
       Classification
       ========================= */
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false, updatable = false)
    private OtpType type;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private OtpStatus status;

    /* =========================
       Attempt Control
       ========================= */
    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts;

    /* =========================
       Validity Window
       ========================= */
    @Column(name = "expires_at", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(nullable = false)
    private boolean used;

    /* =========================
       Security Metadata
       ========================= */
    @Column(name = "ip_address", length = 45, updatable = false)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT", updatable = false)
    private String userAgent;

    @Column(name = "device_id", length = 100, updatable = false)
    private String deviceId;

    @Column(name = "request_id", length = 50, updatable = false)
    private String requestId;

    /* =========================
       Timestamp
       ========================= */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /* =========================
       Lifecycle Safety
       ========================= */
    @PrePersist
    void prePersist() {
        if (status == null) status = OtpStatus.PENDING;
        if (attemptCount < 0) attemptCount = 0;
        if (maxAttempts <= 0) maxAttempts = 3;
        used = false;
    }

    /* =========================
       Domain Logic
       ========================= */

    public boolean isExpired(Clock clock) {
        return expiresAt.isBefore(LocalDateTime.now(clock));
    }

    public boolean canAttempt() {
        return status == OtpStatus.PENDING
                && !used
                && attemptCount < maxAttempts;
    }

    public void registerFailedAttempt() {
        if (!canAttempt()) {
            throw new IllegalStateException("OTP cannot accept more attempts");
        }
        this.attemptCount++;
        if (this.attemptCount >= this.maxAttempts) {
            this.status = OtpStatus.BLOCKED;
            this.used = true;
        }
    }

    public void verify(Clock clock) {
        if (used || status != OtpStatus.PENDING || isExpired(clock)) {
            throw new IllegalStateException("OTP cannot be verified");
        }
        this.status = OtpStatus.VERIFIED;
        this.used = true;
        this.verifiedAt = LocalDateTime.now(clock);
    }

    public void expire() {
        this.status = OtpStatus.EXPIRED;
        this.used = true;
    }

    /* =========================
       Equality (Hibernate-safe)
       ========================= */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Otp other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    /* =========================
       Enums
       ========================= */
    public enum OtpType {
        EMAIL_VERIFICATION,
        PHONE_VERIFICATION,
        TWO_FACTOR_AUTH,
        PASSWORD_RESET,
        KYC_VERIFICATION
    }

    public enum OtpStatus {
        PENDING,
        VERIFIED,
        EXPIRED,
        BLOCKED
    }
}
