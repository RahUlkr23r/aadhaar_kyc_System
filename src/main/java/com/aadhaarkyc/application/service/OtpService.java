package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.model.Otp;
import com.aadhaarkyc.application.model.User;

public interface OtpService {

    String generateAndSendOtp(
            User user,
            String identifier,
            Otp.OtpType type
    );

    boolean verifyOtp(
            User user,
            String identifier,
            Otp.OtpType type,
            String code
    );

    void invalidateOtps(
            User user,
            String identifier,
            Otp.OtpType type
    );

    /**
     * Prevent OTP abuse (resend throttling)
     */
    void validateResendAllowed(
            User user,
            Otp.OtpType type
    );
}
