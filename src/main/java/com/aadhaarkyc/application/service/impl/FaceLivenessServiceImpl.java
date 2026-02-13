package com.aadhaarkyc.application.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aadhaarkyc.application.dto.FaceVerificationRequest;
import com.aadhaarkyc.application.dto.FaceVerificationResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.AuditLog;
import com.aadhaarkyc.application.model.VerificationAttempt;
import com.aadhaarkyc.application.repository.AadhaarKycRepository;
import com.aadhaarkyc.application.repository.VerificationAttemptRepository;
import com.aadhaarkyc.application.service.AuditLogService;
import com.aadhaarkyc.application.service.FaceLivenessService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class FaceLivenessServiceImpl implements FaceLivenessService {

    private final VerificationAttemptRepository verificationAttemptRepository;
    private final AadhaarKycRepository kycRepository;
    private final AuditLogService auditLogService;

    @Value("${aadhaar.face.confidence-threshold:0.55}")
    private BigDecimal minConfidence;

    @Value("${aadhaar.face.max-attempts:3}")
    private int maxAttempts;

    @Override
    public FaceVerificationResponse verifyFaceLiveness(
            FaceVerificationRequest request,
            AadhaarKycApplication app,
            String userId
    ) {

        String sessionId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        /* ================= VALIDATION ================= */

        if (app.getStatus() != AadhaarKycApplication.ApplicationStatus.DOCUMENT_VERIFICATION_PENDING) {
            throw new IllegalStateException("Face verification not allowed in current status");
        }

        if (app.getRetryCount() >= maxAttempts) {
            app.setStatus(AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_FAILED);
            kycRepository.save(app);
            throw new IllegalStateException("Maximum face verification attempts exceeded");
        }

        /* ================= SERVER DECISION (Browser-AI) ================= */

        boolean passed =
                Boolean.TRUE.equals(request.getIsLive())
                && Boolean.TRUE.equals(request.getFaceMatch())
                && request.getConfidence() != null
                && request.getConfidence().compareTo(minConfidence) >= 0;

        /* ================= SAVE ATTEMPT ================= */

        VerificationAttempt attempt =
                verificationAttemptRepository.save(
                        VerificationAttempt.builder()
                                .kycApplication(app)
                                .type(VerificationAttempt.VerificationType.FACE_LIVENESS)
                                .successful(passed)
                                .confidenceScore(request.getConfidence())
                                .metadata(Map.of(
                                        "isLive", request.getIsLive(),
                                        "faceMatch", request.getFaceMatch(),
                                        "blinkCount", request.getBlinkCount(),
                                        "similarityScore", request.getSimilarityScore()
                                ))
                                .sessionId(sessionId)
                                .deviceInfo(request.getDeviceInfo())
                                .ipAddress(request.getIpAddress())
                                .build()
                );

        /* ================= UPDATE KYC ================= */

        app.setLastVerificationAttempt(now);

        if (passed) {
            app.setRetryCount(0);
            app.setFaceVerificationConfidence(request.getConfidence());
            app.setVerificationMethod("BROWSER_AI");
            app.setStatus(AadhaarKycApplication.ApplicationStatus.AADHAAR_VERIFICATION_PENDING);

            auditLogService.logKycEvent(
                    app,
                    AuditLog.Action.FACE_VERIFICATION_COMPLETED,
                    AuditLog.Severity.INFO,
                    "Face verification successful (Browser AI)",
                    app.getUser()
            );
        } else {
            app.setRetryCount(app.getRetryCount() + 1);

            if (app.getRetryCount() >= maxAttempts) {
                app.setStatus(AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_FAILED);
            }

            auditLogService.logKycEvent(
                    app,
                    AuditLog.Action.FACE_VERIFICATION_FAILED,
                    AuditLog.Severity.WARN,
                    "Face verification failed (Browser AI)",
                    app.getUser()
            );
        }

        kycRepository.save(app);

        /* ================= RESPONSE ================= */

        return FaceVerificationResponse.builder()
                .success(passed)
                .status(passed ? "PASSED" : "FAILED")
                .confidence(request.getConfidence())
                .method("BROWSER_AI")
                .verificationId(attempt.getId())
                .sessionId(sessionId)
                .timestamp(now)
                .retryCount(app.getRetryCount())
                .maxRetries(maxAttempts)
                .remainingAttempts(Math.max(0, maxAttempts - app.getRetryCount()))
                .requiresRetry(!passed && app.getRetryCount() < maxAttempts)
                .applicationStatus(app.getStatus().name())
                .nextAction(passed ? "SUBMIT_KYC" : "RETRY_FACE")
                .build();
    }
}
