package com.aadhaarkyc.application.service.impl;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aadhaarkyc.application.dto.AadhaarVerificationResult;
import com.aadhaarkyc.application.service.AadhaarVerificationService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AadhaarVerificationServiceImpl implements AadhaarVerificationService {

    @Value("${aadhaar.verification.simulation.enabled:true}")
    private boolean simulationEnabled;

    @Override
    public AadhaarVerificationResult verifyAadhaar(
            String referenceId,
            String name,
            LocalDate dob,
            String gender) {

        if (simulationEnabled) {
            return simulateVerification(referenceId, name, dob, gender);
        }

        // 🔒 Real implementation would call authorized KYC provider
        throw new UnsupportedOperationException(
                "Live Aadhaar verification not enabled");
    }

    /**
     * SIMULATION ONLY (For project / demo / interview)
     */
    private AadhaarVerificationResult simulateVerification(
            String referenceId,
            String name,
            LocalDate dob,
            String gender) {

        log.info("Simulating Aadhaar verification for refId={}", referenceId);

        // Simulate success rate
        boolean verified = Math.random() > 0.15;

        if (!verified) {
            return AadhaarVerificationResult.builder()
                    .verified(false)
                    .failureReason("Demographic details mismatch")
                    .referenceId(referenceId)
                    .build();
        }

        // Simulated matching logic
        double nameScore = 0.75 + Math.random() * 0.25; // 0.75 – 1.0
        boolean dobMatch = Math.random() > 0.05;
        boolean genderMatch = Math.random() > 0.10;

        return AadhaarVerificationResult.builder()
                .verified(true)
                .nameMatchScore(nameScore)
                .dobMatch(dobMatch)
                .genderMatch(genderMatch)
                .referenceId("UIDAI-" + UUID.randomUUID().toString().substring(0, 10))
                .build();
    }
}
