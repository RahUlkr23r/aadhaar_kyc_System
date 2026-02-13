package com.aadhaarkyc.application.service;

import java.time.LocalDate;

import com.aadhaarkyc.application.dto.AadhaarVerificationResult;

/**
 * Aadhaar Verification Service
 *
 * IMPORTANT:
 * - Does NOT store Aadhaar numbers
 * - Uses referenceId / transactionId (compliance-safe)
 * - Performs demographic verification asynchronously
 * - Can be backed by UIDAI-authorized KYC provider or simulation
 */
public interface AadhaarVerificationService {

    /**
     * Verify Aadhaar demographic details
     *
     * @param referenceId Unique KYC / transaction reference
     * @param name        Name as per Aadhaar
     * @param dob         Date of birth
     * @param gender      Gender
     *
     * @return AadhaarVerificationResult
     *         - verified
     *         - nameMatchScore
     *         - dobMatch
     *         - genderMatch
     *         - providerReferenceId
     *         - failureReason
     */
    AadhaarVerificationResult verifyAadhaar(
            String referenceId,
            String name,
            LocalDate dob,
            String gender
    );
}
