package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.AdminAuditLogResponse;
import com.aadhaarkyc.application.dto.AuditLogStatsResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.AuditLog;
import com.aadhaarkyc.application.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;

public interface AuditLogService {

    /* ================= KYC EVENTS ================= */
    void logKycEvent(
            AadhaarKycApplication application,
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User performedBy
    );

    /* ================= SECURITY EVENTS ================= */
    void logSecurityEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User performedBy
    );

    /* ================= ADMIN EVENTS ================= */
    void logAdminEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            User admin,
            String resourceId,
            String resourceType
    );

    void logAdminEvent(
            AuditLog.Action action,
            AuditLog.Severity severity,
            String description,
            UserDetails admin,
            String resourceId,
            String resourceType
    );

    /* ================= READ APIs ================= */
    Page<AdminAuditLogResponse> getAll(Pageable pageable);
    Page<AdminAuditLogResponse> getByKyc(String kycId, Pageable pageable);
    Page<AdminAuditLogResponse> getByUser(String userId, Pageable pageable);

    /* ================= STATS ================= */
    AuditLogStatsResponse getStats();
}
