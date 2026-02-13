package com.aadhaarkyc.application.dto;

// src/main/java/com/aadhaarkyc/dto/AadhaarKycRequest.java

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import com.aadhaarkyc.application.model.User.Gender;

import java.time.LocalDate;

@Data // ✅ THIS IS THE KEY FIX
public class AadhaarKycRequest {

    @NotBlank(message = "Aadhaar number is required")
    @Pattern(
        regexp = "^[2-9]{1}[0-9]{11}$",
        message = "Invalid Aadhaar number"
    )
    private String aadhaarNumber;

    @NotBlank(message = "Full name as per Aadhaar is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    private String fullName;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private Gender gender;

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address must be less than 500 characters")
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be less than 100 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must be less than 100 characters")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(
        regexp = "^[1-9][0-9]{5}$",
        message = "Invalid pincode"
    )
    private String pincode;
}
