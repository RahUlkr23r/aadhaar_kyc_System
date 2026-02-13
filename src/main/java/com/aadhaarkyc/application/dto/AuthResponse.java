package com.aadhaarkyc.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    
    // ==================== CORE RESPONSE ====================
    
    /**
     * Whether the authentication was successful
     */
    private boolean success;
    
    /**
     * Response message for the user
     */
    private String message;
    
    /**
     * HTTP status code (for client-side handling)
     */
    private Integer statusCode;
    
    /**
     * Response timestamp
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    /**
     * Unique request ID for tracing
     */
    private String requestId;
    
    // ==================== TOKEN INFORMATION ====================
    
    /**
     * JWT Access Token for API calls
     */
    private String accessToken;
    
    /**
     * JWT Refresh Token for getting new access tokens
     */
    private String refreshToken;
    
    /**
     * Token type (usually "Bearer")
     */
    private String tokenType;
    
    /**
     * Access token expiration time in seconds
     */
    private Long expiresIn;
    
    /**
     * Refresh token expiration time in seconds
     */
    private Long refreshExpiresIn;
    
    /**
     * Scope of the token (if applicable)
     */
    private String scope;
    
    // ==================== USER INFORMATION ====================
    
    /**
     * User details
     */
    private UserResponse user;
    
    /**
     * User ID (alternative to nested user object)
     */
    private String userId;
    
    /**
     * User email
     */
    private String email;
    
    /**
     * User phone number
     */
    private String phone;
    
    /**
     * User roles/permissions
     */
    private List<String> roles;
    
    /**
     * User permissions (if different from roles)
     */
    private List<String> permissions;
    
    // ==================== VERIFICATION STATUS ====================
    
    /**
     * Whether email verification is required
     */
    private Boolean requiresVerification;
    
    /**
     * Whether email verification is specifically required
     */
    private Boolean emailVerificationRequired;
    
    /**
     * Whether phone verification is specifically required
     */
    private Boolean phoneVerificationRequired;
    
    /**
     * Email verification status
     */
    private Boolean emailVerified;
    
    /**
     * Phone verification status
     */
    private Boolean phoneVerified;
    
    /**
     * Whether 2FA is required
     */
    private Boolean requires2FA;
    
    /**
     * 2FA method if required (SMS, TOTP, etc.)
     */
    private String twoFactorMethod;
    
    /**
     * 2FA setup required (first time setup)
     */
    private Boolean twoFactorSetupRequired;
    
    // ==================== KYC APPLICATION STATUS ====================
    
    /**
     * Current KYC application status
     */
    private String kycStatus;
    
    /**
     * KYC application reference ID
     */
    private String kycReferenceId;
    
    /**
     * KYC application ID
     */
    private String kycApplicationId;
    
    /**
     * Whether KYC is required
     */
    private Boolean kycRequired;
    
    /**
     * Whether KYC is completed
     */
    private Boolean kycCompleted;
    
    /**
     * KYC verification level achieved
     */
    private String kycVerificationLevel;
    
    // ==================== SECURITY & SESSION INFO ====================
    
    /**
     * Session ID for tracking
     */
    private String sessionId;
    
    /**
     * Whether this is the first login
     */
    private Boolean firstLogin;
    
    /**
     * Password change required (expired password)
     */
    private Boolean passwordChangeRequired;
    
    /**
     * Terms acceptance required
     */
    private Boolean termsAcceptanceRequired;
    
    /**
     * Account lock status
     */
    private Boolean accountLocked;
    
    /**
     * Account lock expiry time if locked
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime accountLockedUntil;
    
    /**
     * Last login time
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastLogin;
    
    /**
     * Failed login attempts count
     */
    private Integer failedLoginAttempts;
    
    /**
     * Max allowed failed attempts
     */
    private Integer maxFailedAttempts;
    
    // ==================== PERFORMANCE METRICS ====================
    
    /**
     * Processing time in milliseconds
     */
    private Long processingTimeMs;
    
    /**
     * Server instance that handled the request
     */
    private String serverInstance;
    
    /**
     * API version
     */
    private String apiVersion;
    
    // ==================== NEXT ACTIONS ====================
    
    /**
     * Recommended next action for the client
     */
    private String nextAction;
    
    /**
     * URL for the next step (if applicable)
     */
    private String nextActionUrl;
    
    /**
     * Time until next action can be performed
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime nextActionAvailableAt;
    
    /**
     * Cooldown period for retry (in minutes)
     */
    private Integer cooldownMinutes;
    
    /**
     * Retry count for current operation
     */
    private Integer retryCount;
    
    /**
     * Maximum retry attempts allowed
     */
    private Integer maxRetries;
    
    /**
     * Whether retry is allowed
     */
    private Boolean retryAllowed;
    
    // ==================== ERROR INFORMATION ====================
    
    /**
     * Error code for client-side handling
     */
    private String errorCode;
    
    /**
     * Detailed error message for debugging
     */
    private String errorMessage;
    
    /**
     * Field-specific errors (for validation errors)
     */
    private List<FieldError> fieldErrors;
    
    /**
     * Stack trace (only in development mode)
     */
    private String stackTrace;
    
    /**
     * Documentation URL for the error
     */
    private String documentationUrl;
    
    // ==================== ADDITIONAL DATA ====================
    
    /**
     * Additional metadata
     */
    private Object metadata;
    
    /**
     * Feature flags enabled for the user
     */
    private List<String> featureFlags;
    
    /**
     * Client-specific configuration
     */
    private Object clientConfig;
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Check if the response indicates successful authentication
     */
    public boolean isAuthenticated() {
        return success && accessToken != null && !accessToken.isEmpty();
    }
    
    /**
     * Check if the user needs to complete verification
     */
    public boolean needsVerification() {
        return Boolean.TRUE.equals(requiresVerification) || 
               Boolean.TRUE.equals(emailVerificationRequired) || 
               Boolean.TRUE.equals(phoneVerificationRequired);
    }
    
    /**
     * Check if the user needs to complete KYC
     */
    public boolean needsKyc() {
        return Boolean.TRUE.equals(kycRequired) && !Boolean.TRUE.equals(kycCompleted);
    }
    
    /**
     * Check if 2FA is required
     */
    public boolean isTwoFactorRequired() {
        return Boolean.TRUE.equals(requires2FA);
    }
    
    /**
     * Get the user's verification status
     */
    public String getVerificationStatus() {
        if (Boolean.TRUE.equals(emailVerified) && Boolean.TRUE.equals(phoneVerified)) {
            return "FULLY_VERIFIED";
        } else if (Boolean.TRUE.equals(emailVerified) && !Boolean.TRUE.equals(phoneVerified)) {
            return "EMAIL_VERIFIED_ONLY";
        } else if (!Boolean.TRUE.equals(emailVerified) && Boolean.TRUE.equals(phoneVerified)) {
            return "PHONE_VERIFIED_ONLY";
        } else {
            return "NOT_VERIFIED";
        }
    }
    
    /**
     * Check if account is temporarily locked
     */
    public boolean isTemporarilyLocked() {
        return Boolean.TRUE.equals(accountLocked) && 
               accountLockedUntil != null && 
               accountLockedUntil.isAfter(LocalDateTime.now());
    }
    
    /**
     * Check if account is permanently locked
     */
    public boolean isPermanentlyLocked() {
        return Boolean.TRUE.equals(accountLocked) && accountLockedUntil == null;
    }
    
    // ==================== BUILDER METHODS ====================
    
    /**
     * Create successful authentication response
     */
    public static AuthResponse success(String accessToken, String refreshToken, UserResponse user) {
        return AuthResponse.builder()
            .success(true)
            .message("Authentication successful")
            .statusCode(200)
            .timestamp(LocalDateTime.now())
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(900L) // 15 minutes
            .refreshExpiresIn(604800L) // 7 days
            .user(user)
            .userId(user != null ? user.getId() : null)
            .email(user != null ? user.getEmail() : null)
            .phone(user != null ? user.getPhone() : null)
            .roles(user != null ? user.getRoles() : null)
            .emailVerified(user != null ? user.getEmailVerified() : null)
            .phoneVerified(user != null ? user.getPhoneVerified() : null)
            .build();
    }
    
    /**
     * Create response for 2FA required
     */
    public static AuthResponse twoFactorRequired(String userId, String twoFactorMethod) {
        return AuthResponse.builder()
            .success(true)
            .message("Two-factor authentication required")
            .statusCode(200)
            .timestamp(LocalDateTime.now())
            .requires2FA(true)
            .twoFactorMethod(twoFactorMethod)
            .userId(userId)
            .nextAction("VERIFY_2FA")
            .nextActionUrl("/api/v1/auth/verify-2fa")
            .build();
    }
    
    /**
     * Create response for verification required
     */
    public static AuthResponse verificationRequired(UserResponse user, Boolean emailRequired, Boolean phoneRequired) {
        return AuthResponse.builder()
            .success(true)
            .message("Account verification required")
            .statusCode(200)
            .timestamp(LocalDateTime.now())
            .requiresVerification(true)
            .emailVerificationRequired(emailRequired)
            .phoneVerificationRequired(phoneRequired)
            .user(user)
            .userId(user != null ? user.getId() : null)
            .emailVerified(user != null ? user.getEmailVerified() : null)
            .phoneVerified(user != null ? user.getPhoneVerified() : null)
            .nextAction("COMPLETE_VERIFICATION")
            .nextActionUrl("/api/v1/auth/verify")
            .build();
    }
    
    /**
     * Create error response
     */
    public static AuthResponse error(String message, String errorCode, Integer statusCode) {
        return AuthResponse.builder()
            .success(false)
            .message(message)
            .errorCode(errorCode)
            .statusCode(statusCode)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Create validation error response
     */
    public static AuthResponse validationError(String message, List<FieldError> fieldErrors) {
        return AuthResponse.builder()
            .success(false)
            .message(message)
            .errorCode("VALIDATION_ERROR")
            .statusCode(400)
            .timestamp(LocalDateTime.now())
            .fieldErrors(fieldErrors)
            .build();
    }
    
    /**
     * Create account locked response
     */
    public static AuthResponse accountLocked(LocalDateTime lockedUntil, Integer failedAttempts) {
        long minutesRemaining = lockedUntil != null ? 
            java.time.Duration.between(LocalDateTime.now(), lockedUntil).toMinutes() : 0;
        
        return AuthResponse.builder()
            .success(false)
            .message("Account is temporarily locked")
            .errorCode("ACCOUNT_LOCKED")
            .statusCode(423) // Locked status
            .timestamp(LocalDateTime.now())
            .accountLocked(true)
            .accountLockedUntil(lockedUntil)
            .failedLoginAttempts(failedAttempts)
            .cooldownMinutes((int) minutesRemaining)
            .nextAction("WAIT_FOR_UNLOCK")
            .nextActionAvailableAt(lockedUntil)
            .build();
    }
    
    // ==================== INNER CLASSES ====================
    
    /**
     * Field error details for validation errors
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldError {
        private String field;
        private String message;
        private String code;
        private Object rejectedValue;
        private List<String> arguments;
    }
}