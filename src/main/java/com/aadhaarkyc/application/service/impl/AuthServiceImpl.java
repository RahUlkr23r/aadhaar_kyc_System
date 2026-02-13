package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.config.JwtService;
import com.aadhaarkyc.application.dto.*;
import com.aadhaarkyc.application.model.*;
import com.aadhaarkyc.application.repository.*;
import com.aadhaarkyc.application.service.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AadhaarKycRepository kycRepository;

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final OtpService otpService;
    private final EmailService emailService;
    private final SmsService smsService;

    /* =====================================================
       REGISTER
       ===================================================== */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email already registered");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalStateException("Phone already registered");
        }

        Role role = roleRepository.findByName(Role.RoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("ROLE_USER not found"));

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(User.UserStatus.ACTIVE)
                .emailVerified(false)
                .phoneVerified(false)
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);

        // send verification OTPs
        resendEmailOtp(user.getEmail(), request.getIpAddress(), request.getDeviceInfo());
        resendPhoneOtp(user.getPhone(), request.getIpAddress(), request.getDeviceInfo());

        return buildAuthResponse(user);
    }

    /* =====================================================
       LOGIN
       ===================================================== */
    @Override
    @Transactional
    public AuthResponse authenticate(AuthRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Invalid credentials");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    /* =====================================================
       VERIFY EMAIL
       ===================================================== */
    @Override
    @Transactional
    public AuthResponse verifyEmail(String email, String otp) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        boolean verified = otpService.verifyOtp(
                user,
                email,
                Otp.OtpType.EMAIL_VERIFICATION,
                otp
        );

        if (!verified) {
            throw new IllegalStateException("Invalid or expired OTP");
        }

        user.setEmailVerified(true);
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    /* =====================================================
       VERIFY PHONE
       ===================================================== */
    @Override
    @Transactional
    public AuthResponse verifyPhone(String phone, String otp) {

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        boolean verified = otpService.verifyOtp(
                user,
                phone,
                Otp.OtpType.PHONE_VERIFICATION,
                otp
        );

        if (!verified) {
            throw new IllegalStateException("Invalid or expired OTP");
        }

        user.setPhoneVerified(true);
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    /* =====================================================
       RESEND OTP
       ===================================================== */
    @Override
    public void resendEmailOtp(String email, String ip, String device) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        String otp = otpService.generateAndSendOtp(
                user,
                email,
                Otp.OtpType.EMAIL_VERIFICATION
        );

        emailService.sendVerificationEmail(
                email,
                otp,
                user.getFullName()
        );
    }

    @Override
    public void resendPhoneOtp(String phone, String ip, String device) {

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        String otp = otpService.generateAndSendOtp(
                user,
                phone,
                Otp.OtpType.PHONE_VERIFICATION
        );

        smsService.sendVerificationSms(phone, otp);
    }

    /* =====================================================
       FORGOT PASSWORD
       ===================================================== */
    @Override
    public void forgotPassword(String email, String ip) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        String resetToken = jwtService.generatePasswordResetToken(user);

        String otp = otpService.generateAndSendOtp(
                user,
                email,
                Otp.OtpType.PASSWORD_RESET
        );

        emailService.sendPasswordResetEmail(
                email,
                resetToken,
                otp,
                user.getFullName()
        );
    }

    /* =====================================================
       RESET PASSWORD
       ===================================================== */
    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {

        if (!jwtService.validatePasswordResetToken(token)) {
            throw new IllegalStateException("Invalid or expired reset token");
        }

        String userId = jwtService.getUserIdFromToken(token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        jwtService.invalidateUserTokens(userId);
    }

    /* =====================================================
       REFRESH TOKEN
       ===================================================== */
    @Override
    public AuthResponse refreshToken(String refreshToken) {

        if (refreshToken.startsWith("Bearer ")) {
            refreshToken = refreshToken.substring(7);
        }

        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw new IllegalStateException("Invalid refresh token");
        }

        String userId = jwtService.getUserIdFromRefreshToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        jwtService.blacklistRefreshToken(refreshToken);

        return buildAuthResponse(user);
    }

    /* =====================================================
       HELPERS
       ===================================================== */
    private AuthResponse buildAuthResponse(User user) {

        String kycStatus = kycRepository.findByUserId(user.getId())
                .map(k -> k.getStatus().name())
                .orElse("NOT_STARTED");

        return AuthResponse.builder()
                .success(true)
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .tokenType("Bearer")
                .user(mapUser(user))
                .emailVerificationRequired(!user.getEmailVerified())
                .phoneVerificationRequired(!user.getPhoneVerified())
                .requiresVerification(
                        !user.getEmailVerified() || !user.getPhoneVerified()
                )
                .kycStatus(kycStatus)
                .build();
    }

    private UserResponse mapUser(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .emailVerified(user.getEmailVerified())
                .phoneVerified(user.getPhoneVerified())
                .status(user.getStatus().name())
                .roles(List.of(user.getRole().getName().name()))
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .build();
    }
}
