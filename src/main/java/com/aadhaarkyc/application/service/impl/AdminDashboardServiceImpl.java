
package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.dto.AdminStatsResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus;
import com.aadhaarkyc.application.repository.AadhaarKycRepository;
import com.aadhaarkyc.application.repository.UserRepository;
import com.aadhaarkyc.application.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final AadhaarKycRepository kycRepository;

    @Override
    public AdminStatsResponse getStats() {

        return AdminStatsResponse.builder()
                .totalUsers(userRepository.count())
                .totalApplications(kycRepository.count())

                .pendingApplications(
                        kycRepository.countByStatus(
                                ApplicationStatus.DOCUMENT_VERIFICATION_PENDING
                        )
                )
                .underReviewApplications(
                        kycRepository.countByStatus(
                                ApplicationStatus.UNDER_REVIEW
                        )
                )
                .verifiedApplications(
                        kycRepository.countByStatus(
                                ApplicationStatus.VERIFIED
                        )
                )
                .rejectedApplications(
                        kycRepository.countByStatus(
                                ApplicationStatus.REJECTED
                        )
                )
                .build();
    }
}
