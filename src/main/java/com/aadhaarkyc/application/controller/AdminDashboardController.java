package com.aadhaarkyc.application.controller;

import com.aadhaarkyc.application.dto.AdminStatsResponse;
import com.aadhaarkyc.application.service.AdminDashboardService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping("/stats")
    public AdminStatsResponse getStats() {
        return dashboardService.getStats();
    }
}
