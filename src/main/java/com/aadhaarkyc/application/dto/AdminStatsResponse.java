package com.aadhaarkyc.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminStatsResponse {

    private long totalUsers;
    private long totalApplications;

    private long pendingApplications;
    private long underReviewApplications;
    private long verifiedApplications;
    private long rejectedApplications;
}
