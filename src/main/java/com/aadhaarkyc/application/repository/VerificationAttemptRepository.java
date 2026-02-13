package com.aadhaarkyc.application.repository;

import com.aadhaarkyc.application.model.VerificationAttempt;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.VerificationAttempt.VerificationType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationAttemptRepository extends
        JpaRepository<VerificationAttempt, String>,
        JpaSpecificationExecutor<VerificationAttempt> {

    /* ================= BASIC ================= */

    List<VerificationAttempt> findByKycApplication(AadhaarKycApplication kycApplication);

    List<VerificationAttempt> findByType(VerificationType type);

    List<VerificationAttempt> findBySuccessful(Boolean successful);

    List<VerificationAttempt> findBySessionId(String sessionId);

    List<VerificationAttempt> findByIpAddress(String ipAddress);

    /* ================= COMBINED ================= */

    List<VerificationAttempt> findByKycApplicationAndType(
            AadhaarKycApplication kycApplication,
            VerificationType type
    );

    List<VerificationAttempt> findByKycApplicationAndTypeAndSuccessful(
            AadhaarKycApplication kycApplication,
            VerificationType type,
            Boolean successful
    );

    List<VerificationAttempt> findByTypeAndSuccessful(
            VerificationType type,
            Boolean successful
    );

    List<VerificationAttempt> findByKycApplicationAndSuccessful(
            AadhaarKycApplication kycApplication,
            Boolean successful
    );

    /* ================= TIME BASED ================= */

    List<VerificationAttempt> findByCreatedAtAfter(LocalDateTime dateTime);

    List<VerificationAttempt> findByCreatedAtBefore(LocalDateTime dateTime);

    List<VerificationAttempt> findByCreatedAtBetween(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    @Query("""
        SELECT v FROM VerificationAttempt v
        WHERE v.kycApplication = :application
          AND v.createdAt BETWEEN :start AND :end
    """)
    List<VerificationAttempt> findByApplicationAndDateRange(
            @Param("application") AadhaarKycApplication application,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /* ================= CONFIDENCE ================= */

    List<VerificationAttempt> findByConfidenceScoreGreaterThanEqual(BigDecimal min);

    List<VerificationAttempt> findByConfidenceScoreLessThanEqual(BigDecimal max);

    List<VerificationAttempt> findByConfidenceScoreBetween(
            BigDecimal min,
            BigDecimal max
    );

    @Query("""
        SELECT v FROM VerificationAttempt v
        WHERE v.kycApplication = :application
          AND v.confidenceScore >= :threshold
    """)
    List<VerificationAttempt> findHighConfidenceAttempts(
            @Param("application") AadhaarKycApplication application,
            @Param("threshold") BigDecimal threshold
    );

    /* ================= LATEST / TOP ================= */

    Optional<VerificationAttempt>
    findFirstByKycApplicationOrderByCreatedAtDesc(AadhaarKycApplication application);

    List<VerificationAttempt> findByKycApplication(
            AadhaarKycApplication application,
            Pageable pageable
    );

    Optional<VerificationAttempt>
    findFirstByKycApplicationOrderByConfidenceScoreDesc(AadhaarKycApplication application);

    /* ================= COUNT ================= */

    long countByKycApplication(AadhaarKycApplication application);

    long countByKycApplicationAndType(
            AadhaarKycApplication application,
            VerificationType type
    );

    @Query("""
        SELECT COUNT(v)
        FROM VerificationAttempt v
        WHERE v.kycApplication = :application
          AND v.createdAt > :since
    """)
    long countRecentAttempts(
            @Param("application") AadhaarKycApplication application,
            @Param("since") LocalDateTime since
    );

    @Query("""
        SELECT COUNT(v)
        FROM VerificationAttempt v
        WHERE v.kycApplication = :application
          AND v.type = :type
          AND v.createdAt > :since
    """)
    long countRecentAttemptsByType(
            @Param("application") AadhaarKycApplication application,
            @Param("type") VerificationType type,
            @Param("since") LocalDateTime since
    );

    /* ================= EXISTS ================= */

    boolean existsByKycApplicationAndSuccessful(
            AadhaarKycApplication application,
            Boolean successful
    );

    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM VerificationAttempt v
        WHERE v.kycApplication = :application
          AND v.createdAt > :since
    """)
    boolean existsRecentAttempt(
            @Param("application") AadhaarKycApplication application,
            @Param("since") LocalDateTime since
    );

    /* ================= BULK ================= */

    @Modifying
    @Transactional
    @Query("""
        DELETE FROM VerificationAttempt v
        WHERE v.createdAt < :cutoff
    """)
    int deleteOlderThan(@Param("cutoff") LocalDateTime cutoff);

    @Modifying
    @Transactional
    int deleteByKycApplication(AadhaarKycApplication application);

    /* ================= SECURITY ================= */

    @Query("""
        SELECT v FROM VerificationAttempt v
        WHERE v.ipAddress = :ip
          AND v.createdAt > :since
        ORDER BY v.createdAt DESC
    """)
    List<VerificationAttempt> findRecentAttemptsByIp(
            @Param("ip") String ip,
            @Param("since") LocalDateTime since
    );

    @Query("""
        SELECT v.ipAddress, COUNT(v)
        FROM VerificationAttempt v
        WHERE v.successful = false
          AND v.createdAt > :since
        GROUP BY v.ipAddress
        HAVING COUNT(v) > :threshold
    """)
    List<Object[]> findSuspiciousIps(
            @Param("since") LocalDateTime since,
            @Param("threshold") long threshold
    );

    /* ================= PERFORMANCE ================= */

    List<VerificationAttempt> findByProcessingTimeMsGreaterThan(Long threshold);
}
