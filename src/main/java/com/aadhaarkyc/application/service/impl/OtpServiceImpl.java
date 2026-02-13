package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.config.CryptoUtil;
import com.aadhaarkyc.application.model.Otp;
import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.repository.OtpRepository;
import com.aadhaarkyc.application.service.OtpService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private final OtpRepository otpRepository;
    private final ObjectProvider<RedisTemplate<String, String>> redisProvider;
    private final Clock clock; // ⏱ bank-grade time source

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${otp.length:6}")
    private int otpLength;

    @Value("${otp.expiry.minutes:5}")
    private int expiryMinutes;

    @Value("${otp.max-attempts:3}")
    private int maxAttempts;

    @Value("${otp.resend.cooldown.seconds:60}")
    private int resendCooldownSeconds;

    /* =====================================================
       GENERATE OTP
       ===================================================== */
    @Override
    @Transactional
    public String generateAndSendOtp(
            User user,
            String identifier,
            Otp.OtpType type
    ) {
        validateResendAllowed(user, type);

        // Expire previous OTPs
        otpRepository.invalidatePendingOtps(user, identifier, type);

        String rawOtp = generateOtp();
        String otpHash = CryptoUtil.sha256(rawOtp);

        Otp otp = Otp.builder()
                .user(user)
                .identifier(identifier)
                .otpHash(otpHash)
                .type(type)
                .expiresAt(LocalDateTime.now(clock).plusMinutes(expiryMinutes))
                .maxAttempts(maxAttempts)
                .build();

        otpRepository.save(otp);
        markOtpSent(user.getId(), type);

        log.info("OTP generated | type={} | {}", type, mask(identifier));
        return rawOtp; // delivery handled by SMS / Email service
    }

    /* =====================================================
       VERIFY OTP (BANK-GRADE)
       ===================================================== */
    @Override
    @Transactional
    public boolean verifyOtp(
            User user,
            String identifier,
            Otp.OtpType type,
            String rawOtp
    ) {
        String inputHash = CryptoUtil.sha256(rawOtp);

        // 🔒 Pessimistic lock prevents OTP replay / race
        Otp otp = otpRepository.findActiveOtpForUpdate(
                user,
                identifier,
                type,
                LocalDateTime.now(clock)
        ).orElse(null);

        if (otp == null) {
            log.warn("OTP invalid or expired | {}", mask(identifier));
            return false;
        }

        // ❌ Wrong OTP
        if (!otp.getOtpHash().equals(inputHash)) {
            otp.registerFailedAttempt();
            otpRepository.save(otp);
            return false;
        }

        // ✅ Correct OTP
        otp.verify(clock);
        otpRepository.save(otp);

        clearRedisOtp(user.getId(), type);

        log.info("OTP verified | type={} | {}", type, mask(identifier));
        return true;
    }

    /* =====================================================
       INVALIDATE OTPs
       ===================================================== */
    @Override
    @Transactional
    public void invalidateOtps(
            User user,
            String identifier,
            Otp.OtpType type
    ) {
        otpRepository.invalidatePendingOtps(user, identifier, type);
        clearRedisOtp(user.getId(), type);
    }

    /* =====================================================
       RESEND THROTTLING (REDIS OPTIONAL)
       ===================================================== */
    @Override
    public void validateResendAllowed(User user, Otp.OtpType type) {
        try {
            RedisTemplate<String, String> redis = redisProvider.getIfAvailable();
            if (redis == null) return;

            String key = resendKey(user.getId(), type);

            if (Boolean.TRUE.equals(redis.hasKey(key))) {
                throw new IllegalStateException(
                        "OTP recently sent. Please wait before retrying."
                );
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.debug("Redis unavailable — resend validation skipped");
        }
    }

    /* =====================================================
       REDIS HELPERS
       ===================================================== */
    private void markOtpSent(String userId, Otp.OtpType type) {
        try {
            RedisTemplate<String, String> redis = redisProvider.getIfAvailable();
            if (redis != null) {
                redis.opsForValue().set(
                        resendKey(userId, type),
                        "SENT",
                        resendCooldownSeconds,
                        TimeUnit.SECONDS
                );
            }
        } catch (Exception e) {
            log.debug("Redis unavailable (OTP cooldown skipped)");
        }
    }

    private void clearRedisOtp(String userId, Otp.OtpType type) {
        try {
            RedisTemplate<String, String> redis = redisProvider.getIfAvailable();
            if (redis != null) {
                redis.delete(resendKey(userId, type));
            }
        } catch (Exception e) {
            log.debug("Redis cleanup skipped");
        }
    }

    /* =====================================================
       UTILITIES
       ===================================================== */
    private String generateOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(RANDOM.nextInt(10));
        }
        return otp.toString();
    }

    private String resendKey(String userId, Otp.OtpType type) {
        return "otp:cooldown:" + userId + ":" + type;
    }

    private String mask(String identifier) {
        if (identifier == null || identifier.length() < 4) return "XXXX";
        return "XXXX" + identifier.substring(identifier.length() - 4);
    }
}
