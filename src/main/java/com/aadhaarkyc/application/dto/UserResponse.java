package com.aadhaarkyc.application.dto;
import java.util.Map;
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
public class UserResponse {
    
    private String id;
    
    private String fullName;
    
    private String email;
    
    private String phone;
    
    private String profilePictureUrl;
    
    private Boolean emailVerified;
    
    private Boolean phoneVerified;
    
    private Boolean twoFactorEnabled;
    
    private String twoFactorMethod;
    
    private String status;
    
    private List<String> roles;
    
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastLogin;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime emailVerifiedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime phoneVerifiedAt;
    
    private String kycStatus;
    
    private String kycReferenceId;
    
    private Double kycConfidenceScore;
    
    private Boolean kycVerified;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime kycVerifiedAt;
    
    private String kycVerifiedBy;
    
    private Integer loginCount;
    
    private String timezone;
    
    private String locale;
    
    private Map<String, Object> preferences;
    
    private Map<String, Object> metadata;
}