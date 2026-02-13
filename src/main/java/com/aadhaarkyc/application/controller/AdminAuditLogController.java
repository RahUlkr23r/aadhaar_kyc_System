package com.aadhaarkyc.application.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aadhaarkyc.application.dto.AdminAuditLogResponse;
import com.aadhaarkyc.application.service.AuditLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Admin Audit Logs")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAuditLogController {

    private final AuditLogService auditLogService;

    /* =========================
       GET ALL AUDIT LOGS
       ========================= */
    @GetMapping
    @Operation(summary = "Get all audit logs (paginated)")
    public ResponseEntity<Page<AdminAuditLogResponse>> getAll(
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                auditLogService.getAll(pageable)
        );
    }

    /* =========================
       GET LOGS BY KYC
       ========================= */
    @GetMapping("/kyc/{kycId}")
    @Operation(summary = "Get audit logs for a KYC application (paginated)")
    public ResponseEntity<Page<AdminAuditLogResponse>> getByKyc(
            @PathVariable String kycId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                auditLogService.getByKyc(kycId, pageable)
        );
    }

    /* =========================
       GET LOGS BY USER
       ========================= */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get audit logs for a user (paginated)")
    public ResponseEntity<Page<AdminAuditLogResponse>> getByUser(
            @PathVariable String userId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                auditLogService.getByUser(userId, pageable)
        );
    }
}
