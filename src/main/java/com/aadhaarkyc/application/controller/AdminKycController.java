  package com.aadhaarkyc.application.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aadhaarkyc.application.dto.AdminKycResponse;
import com.aadhaarkyc.application.service.AdminKycService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/kyc")
@RequiredArgsConstructor
public class AdminKycController {

    private final AdminKycService adminKycService;

    /* ================= GET ALL KYC APPLICATIONS ================= */
    /*
     * Example:
     * GET /admin/kyc
     * GET /admin/kyc?status=UNDER_REVIEW
     * GET /admin/kyc?status=VERIFIED
     */
    @GetMapping
    public ResponseEntity<List<AdminKycResponse>> getAllKycApplications(
            @RequestParam(required = false, defaultValue = "ALL") String status
    ) {
        return ResponseEntity.ok(
                adminKycService.getAllApplications(status)
        );
    }

    /* ================= GET SINGLE KYC ================= */
    /*
     * GET /admin/kyc/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdminKycResponse> getKycById(
            @PathVariable String id
    ) {
        return ResponseEntity.ok(
                adminKycService.getById(id)
        );
    }

    /* ================= APPROVE KYC ================= */
    /*
     * POST /admin/kyc/{id}/approve
     * Body: { "remarks": "All documents verified" }
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approveKyc(
            @PathVariable String id,
            @RequestBody(required = false) ApprovalRequest request
    ) {
        adminKycService.approveKyc(
                id,
                request != null ? request.getRemarks() : null
        );
        return ResponseEntity.ok().build();
    }

    /* ================= REJECT KYC ================= */
    /*
     * POST /admin/kyc/{id}/reject
     * Body: { "reason": "Face mismatch" }
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> rejectKyc(
            @PathVariable String id,
            @RequestBody RejectionRequest request
    ) {
        adminKycService.rejectKyc(id, request.getReason());
        return ResponseEntity.ok().build();
    }

    /* ================= REQUEST DTOs ================= */

    public static class ApprovalRequest {
        private String remarks;

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }

    public static class RejectionRequest {
        private String reason;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
