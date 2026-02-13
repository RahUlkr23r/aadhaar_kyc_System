package com.aadhaarkyc.application.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyOtpRequest {

    @NotBlank
    private String identifier; // email or phone

    @NotBlank
    private String otp;
}