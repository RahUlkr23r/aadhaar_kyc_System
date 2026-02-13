package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.config.SecurityUtil;
import com.aadhaarkyc.application.dto.AdminKycResponse;
import com.aadhaarkyc.application.model.*;
import com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus;
import com.aadhaarkyc.application.repository.AadhaarKycRepository;
import com.aadhaarkyc.application.service.AdminKycService;
import com.aadhaarkyc.application.service.AuditLogService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminKycServiceImpl implements AdminKycService {

    private final AadhaarKycRepository kycRepository;
    private final AuditLogService auditLogService;

    // ✅ CORRECTED: Valid statuses for admin review
    private static final Set<ApplicationStatus> REVIEWABLE_STATUSES = Set.of(
        ApplicationStatus.DOCUMENT_VERIFICATION_PENDING,
        ApplicationStatus.UNDER_REVIEW,
        ApplicationStatus.MANUAL_REVIEW
    );

    /* ================= GET ALL ================= */

    @Override
    @Transactional(readOnly = true)
    public List<AdminKycResponse> getAllApplications(String status) {

        List<AadhaarKycApplication> applications;

        if (status == null || status.isBlank() || status.equalsIgnoreCase("ALL")) {
            applications = kycRepository.findAll();
        } else {
            ApplicationStatus applicationStatus;
            try {
                applicationStatus = ApplicationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException("Invalid KYC status: " + status);
            }
            applications = kycRepository.findByStatus(applicationStatus);
        }

        return applications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* ================= GET ONE ================= */

    @Override
    @Transactional(readOnly = true)
    public AdminKycResponse getById(String id) {

        AadhaarKycApplication app = kycRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("KYC application not found"));

        return mapToResponse(app);
    }

    /* ================= APPROVE ================= */

    @Override
    @Transactional
    public void approveKyc(String applicationId, String remarks) {

        AadhaarKycApplication app =
                kycRepository.findByIdForUpdate(applicationId)
                        .orElseThrow(() -> new IllegalStateException("KYC application not found"));

        if (app.getStatus() == ApplicationStatus.VERIFIED) {
            log.info("KYC {} already verified", applicationId);
            return; // idempotent
        }

        // ✅ CORRECTED: Allow approval from multiple statuses
        if (!REVIEWABLE_STATUSES.contains(app.getStatus())) {
            throw new IllegalStateException(
                    String.format(
                        "Application must be in one of these statuses to be approved: %s. Current status: %s",
                        REVIEWABLE_STATUSES,
                        app.getStatus()
                    )
            );
        }

        app.setStatus(ApplicationStatus.VERIFIED);
        app.setVerifiedAt(LocalDateTime.now());
        app.setVerifiedBy(SecurityUtil.getCurrentUser().getUsername());
        app.setRemarks(remarks);

        kycRepository.save(app);

        auditLogService.logAdminEvent(
                AuditLog.Action.KYC_VERIFIED,
                AuditLog.Severity.INFO,
                "KYC approved by admin. Remarks: " + remarks,
                SecurityUtil.getCurrentUser(),
                app.getId(),
                "KYC_APPLICATION"
        );
    }

    /* ================= REJECT ================= */

    @Override
    @Transactional
    public void rejectKyc(String applicationId, String reason) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalStateException("Rejection reason must be provided");
        }

        AadhaarKycApplication app =
                kycRepository.findByIdForUpdate(applicationId)
                        .orElseThrow(() -> new IllegalStateException("KYC application not found"));

        if (app.getStatus() == ApplicationStatus.REJECTED) {
            log.info("KYC {} already rejected", applicationId);
            return; // idempotent
        }

        // ✅ CORRECTED: Allow rejection from multiple statuses
        if (!REVIEWABLE_STATUSES.contains(app.getStatus())) {
            throw new IllegalStateException(
                    String.format(
                        "Application must be in one of these statuses to be rejected: %s. Current status: %s",
                        REVIEWABLE_STATUSES,
                        app.getStatus()
                    )
            );
        }

        app.setStatus(ApplicationStatus.REJECTED);
        app.setRejectionReason(reason);
        app.setVerifiedBy(SecurityUtil.getCurrentUser().getUsername());
        app.setVerifiedAt(null);

        kycRepository.save(app);

        auditLogService.logAdminEvent(
                AuditLog.Action.KYC_REJECTED,
                AuditLog.Severity.WARN,
                "KYC rejected by admin. Reason: " + reason,
                SecurityUtil.getCurrentUser(),
                app.getId(),
                "KYC_APPLICATION"
        );
    }

    /* ================= MAPPER ================= */

    private AdminKycResponse mapToResponse(AadhaarKycApplication app) {

        User u = app.getUser();

        return AdminKycResponse.builder()
                // KYC
                .kycId(app.getId())
                .referenceId(app.getReferenceId())
                .status(app.getStatus().name())
                .maskedAadhaar(app.getMaskedAadhaar())
                .faceConfidence(app.getFaceVerificationConfidence())
                .submittedAt(app.getSubmittedAt())
                .verifiedAt(app.getVerifiedAt())
                .rejectionReason(app.getRejectionReason())

                // USER
                .userId(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .gender(u.getGender() != null ? u.getGender().name() : null)
                .role(u.getRole().getName().name())
                .userStatus(u.getStatus().name())
                .userCreatedAt(u.getCreatedAt())
                .lastLogin(u.getLastLogin())

                .build();
    }
}