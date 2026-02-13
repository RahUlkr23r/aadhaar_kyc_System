package com.aadhaarkyc.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KYCApplicationWithUser {
    private String id;
    private String referenceId;
    private String status;
    private LocalDateTime submittedAt;
    private LocalDateTime verifiedAt;
    private String rejectionReason;
    private String maskedAadhaar;
    private Double faceConfidence;
    
    private UserInfo user;
    
    private PersonalInfo personalInfo;
    private FaceVerification faceVerification;
    private Documents documents;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private String id;
        private String fullName;
        private String email;
        private String phone;
        private String gender;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalInfo {
        private String aadhaarNumber;
        private String dateOfBirth;
        private String gender;
        private Address address;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Address {
            private String street;
            private String city;
            private String state;
            private String pincode;
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FaceVerification {
        private Double confidence;
        private Boolean isLive;
        private Boolean faceMatch;
        private Integer blinkCount;
        private String imageUrl;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Documents {
        private String aadhaarFrontUrl;
        private String aadhaarBackUrl;
    }
}