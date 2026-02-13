
package com.aadhaarkyc.application.service.impl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aadhaarkyc.application.config.HashUtil;
import com.aadhaarkyc.application.config.SecurityUtil;
import com.aadhaarkyc.application.dto.AadhaarKycClientDto;
import com.aadhaarkyc.application.dto.AadhaarKycRequest;
import com.aadhaarkyc.application.dto.AadhaarKycResponse;
import com.aadhaarkyc.application.dto.AadhaarVerificationResult;
import com.aadhaarkyc.application.dto.DocumentUploadRequest;
import com.aadhaarkyc.application.dto.FaceVerificationRequest;
import com.aadhaarkyc.application.dto.FaceVerificationResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.AuditLog;
import com.aadhaarkyc.application.model.Otp;
import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.repository.AadhaarKycRepository;
import com.aadhaarkyc.application.repository.UserRepository;
import com.aadhaarkyc.application.service.AadhaarKycService;
import com.aadhaarkyc.application.service.AadhaarVerificationService;
import com.aadhaarkyc.application.service.AuditLogService;
import com.aadhaarkyc.application.service.FaceLivenessService;
import com.aadhaarkyc.application.service.FileStorageService;
import com.aadhaarkyc.application.service.OtpService;
import com.aadhaarkyc.application.service.QrCodeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AadhaarKycServiceImpl implements AadhaarKycService {

    private final AadhaarKycRepository kycRepository;
    private final UserRepository userRepository;
    private final OtpService otpService;
    private final FaceLivenessService faceLivenessService;
    private final AadhaarVerificationService aadhaarVerificationService;
    private final QrCodeService qrCodeService;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    @Value("${aadhaar.face.confidence-threshold:0.55}")
    private double minConfidence;

    @Value("${aadhaar.liveness.confidence-threshold:0.55}")
    private double minLivenessConfidence;

    @Value("${aadhaar.face.max-attempts:3}")
    private int maxAttempts;

    /* ================= CLIENT CONFIG ================= */

    @Override
    @Transactional(readOnly = true)
    public AadhaarKycClientDto getClientConfig() {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        
        BigDecimal faceThreshold = BigDecimal.valueOf(minConfidence);
        BigDecimal livenessThreshold = BigDecimal.valueOf(minLivenessConfidence);
        
        // ✅ FIX: Check if face verification is allowed
        boolean canVerifyFace = app.getStatus() == AadhaarKycApplication.ApplicationStatus.DOCUMENT_VERIFICATION_PENDING
                || app.getStatus() == AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_FAILED;
        
        // ✅ FIX: Calculate remaining attempts correctly
        int remainingAttempts = Math.max(0, maxAttempts - app.getRetryCount());

        return AadhaarKycClientDto.builder()
                .kycId(app.getId())
                .referenceId(app.getReferenceId())
                .aadhaarPhotoUrl(
                    app.getAadhaarPhotoUrl() != null 
                        ? app.getAadhaarPhotoUrl() 
                        : app.getDocumentFrontUrl()
                )
                .applicationStatus(app.getStatus().name())
                .minFaceMatchConfidence(faceThreshold)
                .minLivenessConfidence(livenessThreshold)
                .maxAttempts(maxAttempts)
                .retryCount(app.getRetryCount())
                .remainingAttempts(remainingAttempts)
                .serverTime(System.currentTimeMillis())
                .faceVerificationAllowed(canVerifyFace)
                .verificationMethod("BROWSER_AI")
                .build();
    }

    /* ================= FACE VERIFICATION ================= */

    @Override
    @Transactional
    public AadhaarKycResponse verifyFace(FaceVerificationRequest request) {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        String userId = SecurityUtil.getCurrentUserId();
        
        log.info("Face verification request received - User: {}, KYC: {}", userId, app.getReferenceId());
        
        // ✅ FIX: Check if face verification is allowed
        if (app.getStatus() != AadhaarKycApplication.ApplicationStatus.DOCUMENT_VERIFICATION_PENDING) {
            throw new IllegalStateException(
                String.format("Face verification not allowed in current status: %s", app.getStatus())
            );
        }
        
        // ✅ FIX: Check retry count
        if (app.getRetryCount() >= maxAttempts) {
            app.setStatus(AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_FAILED);
            kycRepository.save(app);
            
            throw new IllegalStateException(
                String.format("Maximum verification attempts (%d) reached. Please contact support.", maxAttempts)
            );
        }
        
        // ✅ FIX: Process verification through FaceLivenessService
        FaceVerificationResponse response = faceLivenessService.verifyFaceLiveness(request, app, userId);
        
        log.info("Face verification response - Success: {}, Confidence: {}, Message: {}", 
            response.isSuccess(), response.getConfidence(), response.getMessage());
        
        if (!response.isSuccess()) {
            // ❌ Verification failed
            app.setRetryCount(app.getRetryCount() + 1);
            
            if (app.getRetryCount() >= maxAttempts) {
                app.setStatus(AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_FAILED);
            }
            
            kycRepository.save(app);
            
            auditLogService.logKycEvent(
                app,
                AuditLog.Action.FACE_VERIFICATION_FAILED,
                AuditLog.Severity.WARN,
                String.format("Face verification failed. Attempt %d/%d", app.getRetryCount(), maxAttempts),
                app.getUser()
            );
            
            throw new IllegalStateException(
                response.getMessage() != null 
                    ? response.getMessage()
                    : "Face verification failed. Please try again."
            );
        }
        
        // ✅ Verification passed
        app.setFaceVerificationConfidence(response.getConfidence());
        app.setVerificationMethod("BROWSER_AI");
        app.setRetryCount(0); // Reset on success
        
        // ✅ FIX: Determine next status based on faceMatch flag
        if (Boolean.TRUE.equals(request.getFaceMatch())) {
            // Face matched with Aadhaar photo
            app.setStatus(AadhaarKycApplication.ApplicationStatus.AADHAAR_VERIFICATION_PENDING);
        } else {
            // Only liveness passed, face didn't match well
            app.setStatus(AadhaarKycApplication.ApplicationStatus.MANUAL_REVIEW);
        }
        
        kycRepository.save(app);
        
        auditLogService.logKycEvent(
            app,
            AuditLog.Action.FACE_VERIFICATION_COMPLETED,
            AuditLog.Severity.INFO,
            String.format("Face verification completed. Confidence: %s", response.getConfidence()),
            app.getUser()
        );
        
        return mapToResponse(app);
    }

    /* ================= SUBMIT KYC ================= */

    @Override
    @Transactional
    public AadhaarKycResponse submitKyc() {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        
        // ✅ FIX: Check if KYC can be submitted
        if (app.getStatus() != AadhaarKycApplication.ApplicationStatus.AADHAAR_VERIFICATION_PENDING) {
            throw new IllegalStateException(
                String.format("Cannot submit KYC in current status: %s", app.getStatus())
            );
        }
        
        otpService.generateAndSendOtp(
            app.getUser(),
            app.getUser().getPhone(),
            Otp.OtpType.KYC_VERIFICATION
        );
        
        app.setStatus(AadhaarKycApplication.ApplicationStatus.SUBMITTED);
        app.setSubmittedAt(LocalDateTime.now());
        kycRepository.save(app);
        
        auditLogService.logKycEvent(
            app,
            AuditLog.Action.KYC_SUBMITTED,
            AuditLog.Severity.INFO,
            "KYC submitted for OTP verification",
            app.getUser()
        );
        
        return mapToResponse(app);
    }

    /* ================= OTHER METHODS (REST SIMILAR) ================= */

    @Override
    @Transactional(readOnly = true)
    public AadhaarKycResponse getCurrentUserKyc() {
        return mapToResponse(getCurrentUserKycEntity());
    }

    @Override
    @Transactional
    public AadhaarKycResponse initiateKyc(AadhaarKycRequest request) {
        User user = getCurrentUser();
        
        AadhaarKycApplication app = AadhaarKycApplication.builder()
            .user(user)
            .aadhaarNumberHash(HashUtil.sha256(request.getAadhaarNumber()))
            .aadhaarLast4(request.getAadhaarNumber().substring(8))
            .aadhaarName(request.getFullName())
            .aadhaarDob(request.getDateOfBirth())
            .aadhaarGender(request.getGender() != null ? request.getGender().name() : null)
            .aadhaarAddress(formatAddress(request))
            .status(AadhaarKycApplication.ApplicationStatus.DRAFT)
            .referenceId(generateReferenceId())
            .retryCount(0)
            .build();
        
        kycRepository.save(app);
        
        auditLogService.logKycEvent(
            app,
            AuditLog.Action.KYC_CREATED,
            AuditLog.Severity.INFO,
            "KYC initiated",
            user
        );
        
        return mapToResponse(app);
    }

    @Override
    @Transactional
    public AadhaarKycResponse uploadDocuments(DocumentUploadRequest request) {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        
        if (app.getStatus() != AadhaarKycApplication.ApplicationStatus.DRAFT) {
            throw new IllegalStateException("Cannot upload documents in current status");
        }
        
        app.setDocumentFrontUrl(
            fileStorageService.uploadImage(
                request.getAadhaarFront(),
                "aadhaar/front",
                "aadhaar_front_" + UUID.randomUUID()
            )
        );
        
        app.setDocumentBackUrl(
            fileStorageService.uploadImage(
                request.getAadhaarBack(),
                "aadhaar/back",
                "aadhaar_back_" + UUID.randomUUID()
            )
        );
        
        app.setStatus(AadhaarKycApplication.ApplicationStatus.DOCUMENT_VERIFICATION_PENDING);
        kycRepository.save(app);
        
        auditLogService.logKycEvent(
            app,
            AuditLog.Action.DOCUMENT_UPLOADED,
            AuditLog.Severity.INFO,
            "Documents uploaded",
            app.getUser()
        );
        
        return mapToResponse(app);
    }

    @Override
    @Transactional
    public AadhaarKycResponse verifyOtp(String otp) {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        
        otpService.verifyOtp(
            app.getUser(),
            app.getUser().getPhone(),
            Otp.OtpType.KYC_VERIFICATION,
            otp
        );
        
        app.setStatus(AadhaarKycApplication.ApplicationStatus.UNDER_REVIEW);
        kycRepository.save(app);
        
        verifyAadhaarAsync(app.getId());
        return mapToResponse(app);
    }
 @Async
    @Transactional
    public void verifyAadhaarAsync(String kycId) {

        AadhaarKycApplication app = kycRepository.findById(kycId).orElseThrow();

        AadhaarVerificationResult result =
                aadhaarVerificationService.verifyAadhaar(
                        app.getReferenceId(),
                        app.getAadhaarName(),
                        app.getAadhaarDob(),
                        app.getAadhaarGender());

        if (result.isVerified()
                && result.getNameMatchScore() >= 0.55
                && result.isDobMatch()) {

            app.setStatus(AadhaarKycApplication.ApplicationStatus.VERIFIED);
            app.setVerifiedAt(LocalDateTime.now());

        } else {
            app.setStatus(AadhaarKycApplication.ApplicationStatus.MANUAL_REVIEW);
            app.setRejectionReason(
                    result.getFailureReason() != null
                            ? result.getFailureReason()
                            : "Low Aadhaar match confidence");
        }

        kycRepository.save(app);
    }

    @Override
    public String generateQrCode() {
        AadhaarKycApplication app = getCurrentUserKycEntity();
        
        if (app.getStatus() != AadhaarKycApplication.ApplicationStatus.VERIFIED) {
            throw new IllegalStateException("KYC not verified");
        }
        
        String qrUrl = qrCodeService.generateQrCode(
            Map.of(
                "kycId", app.getId(),
                "referenceId", app.getReferenceId(),
                "status", app.getStatus().name()
            ),
            app.getReferenceId()
        );
        
        app.setQrCodeUrl(qrUrl);
        kycRepository.save(app);
        
        return qrUrl;
    }

    /* ================= UTILITY METHODS ================= */

    private AadhaarKycApplication getCurrentUserKycEntity() {
        return kycRepository.findByUserId(SecurityUtil.getCurrentUserId())
            .orElseThrow(() -> new IllegalStateException("KYC not found"));
    }

    private User getCurrentUser() {
        return userRepository.findById(SecurityUtil.getCurrentUserId())
            .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    private String generateReferenceId() {
        return "AKYC-" + UUID.randomUUID()
            .toString()
            .substring(0, 8)
            .toUpperCase();
    }

    private String formatAddress(AadhaarKycRequest r) {
        return String.format(
            "%s, %s, %s - %s",
            r.getAddress(),
            r.getCity(),
            r.getState(),
            r.getPincode()
        );
    }

    private AadhaarKycResponse mapToResponse(AadhaarKycApplication app) {
        return AadhaarKycResponse.builder()
            .kycId(app.getId())
            .referenceId(app.getReferenceId())
            .status(app.getStatus().name())
            .aadhaarName(app.getAadhaarName())
            .aadhaarDob(app.getAadhaarDob())
            .aadhaarGender(app.getAadhaarGender())
            .aadhaarAddress(app.getAadhaarAddress())
            .maskedAadhaar(app.getMaskedAadhaar())
            .documentFrontUrl(app.getDocumentFrontUrl())
            .documentBackUrl(app.getDocumentBackUrl())
            .livePhotoUrl(app.getLivePhotoUrl())
            .qrCodeUrl(app.getQrCodeUrl())
            .faceVerificationConfidence(app.getFaceVerificationConfidence())
            .rejectionReason(app.getRejectionReason())
            .createdAt(app.getCreatedAt())
            .submittedAt(app.getSubmittedAt())
            .verifiedAt(app.getVerifiedAt())
            .build();
    }
}