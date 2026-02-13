package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.AdminUserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {
    Page<AdminUserResponse> getUsers(
        String search, 
        String role, 
        String status, 
        Boolean emailVerified, 
        Boolean phoneVerified, 
        Pageable pageable
    );
}