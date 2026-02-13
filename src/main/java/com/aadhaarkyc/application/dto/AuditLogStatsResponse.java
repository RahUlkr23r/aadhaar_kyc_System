package com.aadhaarkyc.application.dto;


import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class AuditLogStatsResponse {

    private long totalLogs;
    private Map<String, Long> countByAction;
    private Map<String, Long> countBySeverity;
}
