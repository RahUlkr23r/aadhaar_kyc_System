package com.aadhaarkyc.application.controller;

import com.aadhaarkyc.application.dto.*;
import com.aadhaarkyc.application.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Auth & verification APIs")
public class AuthController {

    private final AuthService authService;

    /* ================= REGISTER ================= */

    @PostMapping("/register")
    @Operation(summary = "Register user")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        request.setIpAddress(httpRequest.getRemoteAddr());
        request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registration successful",
                        authService.register(request)
                )
        );
    }

    /* ================= LOGIN ================= */

    @PostMapping("/login")
    @Operation(summary = "Login user")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody AuthRequest request,
            HttpServletRequest httpRequest
    ) {
        request.setIpAddress(httpRequest.getRemoteAddr());
        request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Login successful",
                        authService.authenticate(request)
                )
        );
    }

    /* ================= VERIFY EMAIL OTP ================= */

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email using OTP")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyEmail(
            @Valid @RequestBody VerifyOtpRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Email verified successfully",
                        authService.verifyEmail(
                                request.getIdentifier(),
                                request.getOtp()
                        )
                )
        );
    }

    /* ================= VERIFY PHONE OTP ================= */

    @PostMapping("/verify-phone")
    @Operation(summary = "Verify phone using OTP")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyPhone(
            @Valid @RequestBody VerifyOtpRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Phone verified successfully",
                        authService.verifyPhone(
                                request.getIdentifier(),
                                request.getOtp()
                        )
                )
        );
    }

    /* ================= RESEND EMAIL OTP ================= */

    @PostMapping("/resend-email-otp")
    @Operation(summary = "Resend email OTP")
    public ResponseEntity<ApiResponse<Void>> resendEmailOtp(
            @RequestParam String email,
            HttpServletRequest request
    ) {
        authService.resendEmailOtp(
                email,
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );

        return ResponseEntity.ok(
                ApiResponse.success("Email OTP resent", null)
        );
    }

    /* ================= RESEND PHONE OTP ================= */

    @PostMapping("/resend-phone-otp")
    @Operation(summary = "Resend phone OTP")
    public ResponseEntity<ApiResponse<Void>> resendPhoneOtp(
            @RequestParam String phone,
            HttpServletRequest request
    ) {
        authService.resendPhoneOtp(
                phone,
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );

        return ResponseEntity.ok(
                ApiResponse.success("Phone OTP resent", null)
        );
    }

    /* ================= FORGOT PASSWORD ================= */

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @RequestParam String email,
            HttpServletRequest request
    ) {
        authService.forgotPassword(email, request.getRemoteAddr());
        return ResponseEntity.ok(
                ApiResponse.success("Password reset email sent", null)
        );
    }

    /* ================= RESET PASSWORD ================= */

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword
    ) {
        authService.resetPassword(token, newPassword);
        return ResponseEntity.ok(
                ApiResponse.success("Password reset successful", null)
        );
    }

    /* ================= REFRESH TOKEN ================= */

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @RequestHeader("Authorization") String refreshToken
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Token refreshed",
                        authService.refreshToken(refreshToken)
                )
        );
    }
}