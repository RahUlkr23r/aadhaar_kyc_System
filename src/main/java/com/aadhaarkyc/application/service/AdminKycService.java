package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.AdminKycResponse;
import java.util.List;

public interface AdminKycService {

    /**
     * Get all KYC applications (optionally filtered by status)
     */
    List<AdminKycResponse> getAllApplications(String status);

    /**
     * Get single KYC application by ID
     */
    AdminKycResponse getById(String id);

    /**
     * Approve KYC application
     */
    void approveKyc(String applicationId, String remarks);

    /**
     * Reject KYC application
     */
    void rejectKyc(String applicationId, String reason);
}