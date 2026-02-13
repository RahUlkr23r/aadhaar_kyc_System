package com.aadhaarkyc.application.repository;

import com.aadhaarkyc.application.model.Otp;
import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.model.Otp.OtpStatus;
import com.aadhaarkyc.application.model.Otp.OtpType;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, String> {

    /* =====================================================
       FETCH ACTIVE OTP (LOCKED – BANK GRADE)
       ===================================================== */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o FROM Otp o
        WHERE o.user = :user
          AND o.identifier = :identifier
          AND o.type = :type
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
          AND o.expiresAt > :now
          AND o.used = false
          AND o.attemptCount < o.maxAttempts
        ORDER BY o.createdAt DESC
    """)
    Optional<Otp> findActiveOtpForUpdate(
            @Param("user") User user,
            @Param("identifier") String identifier,
            @Param("type") OtpType type,
            @Param("now") LocalDateTime now
    );

    /* =====================================================
       FIND ACTIVE OTP (READ-ONLY)
       ===================================================== */
    @Query("""
        SELECT o FROM Otp o
        WHERE o.user = :user
          AND o.identifier = :identifier
          AND o.type = :type
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
          AND o.expiresAt > :now
          AND o.used = false
          AND o.attemptCount < o.maxAttempts
    """)
    Optional<Otp> findActiveOtp(
            @Param("user") User user,
            @Param("identifier") String identifier,
            @Param("type") OtpType type,
            @Param("now") LocalDateTime now
    );

    /* =====================================================
       INVALIDATE OLD OTPs
       ===================================================== */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Otp o
        SET o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.EXPIRED,
            o.used = true
        WHERE o.user = :user
          AND o.identifier = :identifier
          AND o.type = :type
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
          AND o.used = false
    """)
    int invalidatePendingOtps(
            @Param("user") User user,
            @Param("identifier") String identifier,
            @Param("type") OtpType type
    );

    /* =====================================================
       INCREMENT ATTEMPTS (ATOMIC)
       ===================================================== */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Otp o
        SET o.attemptCount = o.attemptCount + 1
        WHERE o.id = :otpId
    """)
    void incrementAttempt(@Param("otpId") String otpId);

    /* =====================================================
       BLOCK OTP AFTER MAX ATTEMPTS
       ===================================================== */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Otp o
        SET o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.BLOCKED,
            o.used = true
        WHERE o.id = :otpId
          AND o.attemptCount >= o.maxAttempts
    """)
    void blockOtp(@Param("otpId") String otpId);

    /* =====================================================
       MARK OTP VERIFIED
       ===================================================== */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Otp o
        SET o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.VERIFIED,
            o.verifiedAt = :verifiedAt,
            o.used = true
        WHERE o.id = :otpId
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
          AND o.used = false
    """)
    int markAsVerified(
            @Param("otpId") String otpId,
            @Param("verifiedAt") LocalDateTime verifiedAt
    );

    /* =====================================================
       COUNT ACTIVE OTPs (ABUSE DETECTION)
       ===================================================== */
    @Query("""
        SELECT COUNT(o) FROM Otp o
        WHERE o.user = :user
          AND o.identifier = :identifier
          AND o.type = :type
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
          AND o.expiresAt > :now
          AND o.used = false
    """)
    long countActiveOtps(
            @Param("user") User user,
            @Param("identifier") String identifier,
            @Param("type") OtpType type,
            @Param("now") LocalDateTime now
    );

    /* =====================================================
       FIND ALL ACTIVE OTPs BY USER & TYPE
       ===================================================== */
    @Query("""
        SELECT o FROM Otp o
        WHERE o.user = :user
          AND o.type = :type
          AND o.status = com.aadhaarkyc.application.model.Otp.OtpStatus.PENDING
    """)
    List<Otp> findByUserAndType(
            @Param("user") User user,
            @Param("type") OtpType type
    );

    /* =====================================================
       CLEANUP (SCHEDULED JOB)
       ===================================================== */
    @Modifying
    @Transactional
    @Query("""
        DELETE FROM Otp o
        WHERE o.expiresAt < :cutoff
    """)
    int deleteExpiredOtps(@Param("cutoff") LocalDateTime cutoff);
}
