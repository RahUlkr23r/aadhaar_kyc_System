package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.dto.AdminUserResponse;
import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.model.Role;
import com.aadhaarkyc.application.repository.UserRepository;
import com.aadhaarkyc.application.service.AdminUserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;

    @Override
    public Page<AdminUserResponse> getUsers(
            String search, 
            String role, 
            String status, 
            Boolean emailVerified, 
            Boolean phoneVerified, 
            Pageable pageable) {
        
        log.info("Fetching users with filters - search: {}, role: {}, status: {}, emailVerified: {}, phoneVerified: {}", 
                 search, role, status, emailVerified, phoneVerified);
        
        // Parse role
        Role.RoleName roleEnum = null;
        if (StringUtils.hasText(role) && !role.equalsIgnoreCase("ALL")) {
            try {
                // Convert role string to RoleName enum
                roleEnum = Role.RoleName.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid role provided: {}. Using null filter.", role);
                roleEnum = null;
            }
        }
        
        // Parse status
        User.UserStatus statusEnum = null;
        if (StringUtils.hasText(status) && !status.equalsIgnoreCase("ALL")) {
            try {
                statusEnum = User.UserStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status provided: {}. Using null filter.", status);
                statusEnum = null;
            }
        }
        
        Page<User> users = userRepository.findUsersWithFilters(
            search, 
            roleEnum, 
            statusEnum, 
            emailVerified, 
            phoneVerified, 
            pageable
        );
        
        return users.map(this::mapToAdminUserResponse);
    }
    
    private AdminUserResponse mapToAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole() != null ? user.getRole().getName().name() : "UNKNOWN")
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .emailVerified(user.getEmailVerified())
                .phoneVerified(user.getPhoneVerified())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .build();
    }
}