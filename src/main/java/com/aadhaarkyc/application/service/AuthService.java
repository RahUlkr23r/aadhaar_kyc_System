package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.*;

public interface AuthService {

    /* ================= REGISTER & LOGIN ================= */

    AuthResponse register(RegisterRequest request);

    AuthResponse authenticate(AuthRequest request);

    /* ================= OTP VERIFICATION ================= */

    AuthResponse verifyEmail(String email, String otp);

    AuthResponse verifyPhone(String phone, String otp);

    /* ================= RESEND OTP ================= */

    void resendEmailOtp(String email, String ipAddress, String deviceInfo);

    void resendPhoneOtp(String phone, String ipAddress, String deviceInfo);

    /* ================= PASSWORD RESET ================= */

    void forgotPassword(String email, String ipAddress);

    void resetPassword(String token, String newPassword);

    /* ================= TOKEN ================= */

    AuthResponse refreshToken(String refreshToken);
}