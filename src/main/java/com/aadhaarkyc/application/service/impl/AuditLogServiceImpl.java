package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.dto.AdminAuditLogResponse;
import com.aadhaarkyc.application.dto.AuditLogStatsResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.AuditLog;
import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.repository.AuditLogRepository;
import com.aadhaarkyc.application.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final HttpServletRequest request;

    /* ================= WRITE EVENTS ================= */

    @Override
    public void logKycEvent(
            AadhaarKycApplication application,
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User performedBy
    ) {
        saveLog(application, action, severity, description, performedBy,
                application != null ? application.getId() : null,
                "KYC_APPLICATION");
    }

    @Override
    public void logSecurityEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User performedBy
    ) {
        saveLog(null, action, severity, description, performedBy,
                performedBy != null ? performedBy.getId() : null,
                "SECURITY");
    }

    @Override
    public void logAdminEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User admin,
            String resourceId,
            String resourceType
    ) {
        saveLog(null, action, severity, description, admin, resourceId, resourceType);
    }

    @Override
    public void logAdminEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            UserDetails adminDetails,
            String resourceId,
            String resourceType
    ) {
        saveLog(null, action, severity, description,
                resolveUser(adminDetails), resourceId, resourceType);
    }

    /* ================= READ APIs ================= */

    @Override
    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getAll(Pageable pageable) {
        return auditLogRepository.findAll(pageable).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getByKyc(String kycId, Pageable pageable) {
        return auditLogRepository.findByKycApplicationId(kycId, pageable)
                .map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getByUser(String userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable)
                .map(this::mapToDto);
    }

    /* ================= STATS ================= */

    @Override
    @Transactional(readOnly = true)
    public AuditLogStatsResponse getStats() {

        Map<String, Long> byAction = auditLogRepository.countByAction()
                .stream()
                .collect(Collectors.toMap(
                        r -> r[0].toString(),
                        r -> (Long) r[1]
                ));

        Map<String, Long> bySeverity = auditLogRepository.countBySeverity()
                .stream()
                .collect(Collectors.toMap(
                        r -> r[0].toString(),
                        r -> (Long) r[1]
                ));

        return AuditLogStatsResponse.builder()
                .totalLogs(auditLogRepository.count())
                .countByAction(byAction)
                .countBySeverity(bySeverity)
                .build();
    }

    /* ================= CORE SAVE ================= */

    private void saveLog(
            AadhaarKycApplication application,
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User performedBy,
            String resourceId,
            String resourceType
    ) {
        try {
            AuditLog logEntry = AuditLog.builder()
                    .kycApplication(application)
                    .user(performedBy)
                    .action(action)
                    .severity(severity)
                    .description(description)
                    .performedBy(
                            performedBy != null ? performedBy.getEmail() : getActorName()
                    )
                    .resourceId(resourceId)
                    .resourceType(resourceType)
                    .ipAddress(getClientIp())
                    .userAgent(request.getHeader("User-Agent"))
                    .correlationId(request.getHeader("X-Correlation-Id"))
                    .build();

            auditLogRepository.save(logEntry);

        } catch (Exception e) {
            log.error("Failed to save audit log [{}]", action, e);
        }
    }

    /* ================= ENTITY → DTO ================= */

    private AdminAuditLogResponse mapToDto(AuditLog log) {
        return AdminAuditLogResponse.builder()
                .id(log.getId())
                .action(log.getAction().name())
                .severity(log.getSeverity().name())
                .description(log.getDescription())

                .resourceType(log.getResourceType())
                .resourceId(log.getResourceId())

                .kycApplicationId(
                        log.getKycApplication() != null
                                ? log.getKycApplication().getId()
                                : null
                )
                .kycReferenceId(
                        log.getKycApplication() != null
                                ? log.getKycApplication().getReferenceId()
                                : null
                )

                .userId(
                        log.getUser() != null
                                ? log.getUser().getId()
                                : null
                )
                .userEmail(
                        log.getUser() != null
                                ? log.getUser().getEmail()
                                : null
                )
                .userFullName(
                        log.getUser() != null
                                ? log.getUser().getFullName()
                                : null
                )

                .performedBy(log.getPerformedBy())
                .ipAddress(log.getIpAddress())
                .userAgent(log.getUserAgent())
                .correlationId(log.getCorrelationId())
                .createdAt(log.getCreatedAt())
                .build();
    }

    /* ================= HELPERS ================= */

    private User resolveUser(UserDetails userDetails) {
        if (userDetails instanceof User user) return user;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User user) return user;

        return null;
    }

    private String getActorName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "SYSTEM";
    }

    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        return (ip == null || ip.isBlank())
                ? request.getRemoteAddr()
                : ip.split(",")[0].trim();
    }
}