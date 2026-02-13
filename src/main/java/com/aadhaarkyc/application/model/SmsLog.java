package com.aadhaarkyc.application.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "sms_logs",
    indexes = {
        @Index(name = "idx_sms_phone", columnList = "phone"),
        @Index(name = "idx_sms_type", columnList = "sms_type"),
        @Index(name = "idx_sms_provider", columnList = "provider"),
        @Index(name = "idx_sms_sent_at", columnList = "sent_at"),
        @Index(name = "idx_sms_success", columnList = "success"),
        @Index(name = "idx_sms_request_id", columnList = "request_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsLog {

    /* =========================
       Primary Key
       ========================= */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    /* =========================
       Recipient Details
       ========================= */
    @Column(nullable = false, length = 20)
    private String phone; // ⚠️ consider masking while logging

    /* =========================
       Message Details
       ========================= */
    @Column(columnDefinition = "TEXT")
    private String message; // ⚠️ avoid logging OTP in plaintext

    @Column(name = "sms_type", length = 50, nullable = false)
    private String smsType; // OTP, KYC_STATUS, ALERT

    /* =========================
       Provider Details
       ========================= */
    @Column(length = 30)
    private String provider; // Twilio, AWS SNS, Msg91

    @Column(nullable = false)
    private Boolean success;

    @Column(name = "provider_response", columnDefinition = "TEXT")
    private String providerResponse;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /* =========================
       Delivery & Error Info
       ========================= */
    @Column(name = "delivery_status", length = 30)
    private String deliveryStatus; // SENT, DELIVERED, FAILED

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /* =========================
       Correlation & Security
       ========================= */
    @Column(name = "request_id", length = 50)
    private String requestId; // correlation id

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /* =========================
       Timestamp
       ========================= */
    @CreationTimestamp
    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime sentAt;
}
