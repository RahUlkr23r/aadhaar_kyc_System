package com.aadhaarkyc.application.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus;
import com.aadhaarkyc.application.model.User;

@Repository
public interface AadhaarKycRepository
        extends JpaRepository<AadhaarKycApplication, String>,
                JpaSpecificationExecutor<AadhaarKycApplication> {

    /* =====================================================
       BASIC LOOKUPS
       ===================================================== */

    Optional<AadhaarKycApplication> findByUserId(String userId);

    Optional<AadhaarKycApplication> findByReferenceId(String referenceId);

    boolean existsByUserId(String userId);

    Optional<AadhaarKycApplication> findByAadhaarNumberHash(String aadhaarNumberHash);

    boolean existsByAadhaarNumberHash(String aadhaarNumberHash);

    List<AadhaarKycApplication> findByAadhaarLast4(String aadhaarLast4);

    /* =====================================================
       LOCKING (BANK-GRADE)
       ===================================================== */

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AadhaarKycApplication a where a.id = :id")
    Optional<AadhaarKycApplication> findByIdForUpdate(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select a from AadhaarKycApplication a
        where a.status = :status
    """)
    List<AadhaarKycApplication> findAllByStatusForUpdate(
            @Param("status") ApplicationStatus status
    );

    /* =====================================================
       STATUS-BASED QUERIES
       ===================================================== */

    List<AadhaarKycApplication> findByStatus(ApplicationStatus status);

    List<AadhaarKycApplication> findByStatusIn(List<ApplicationStatus> statuses);

    // ✅ ADD THIS: Count by status method
    long countByStatus(ApplicationStatus status);

    @Query("""
        select a from AadhaarKycApplication a
        where a.status in (
            com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.DOCUMENT_VERIFICATION_PENDING,
            com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.FACE_VERIFICATION_PENDING,
            com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.AADHAAR_VERIFICATION_PENDING
        )
    """)
    List<AadhaarKycApplication> findPendingVerifications();

    /* =====================================================
       TIME-BASED QUERIES
       ===================================================== */

    List<AadhaarKycApplication> findByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    List<AadhaarKycApplication> findBySubmittedAtIsNotNull();

    @Query("""
        select a from AadhaarKycApplication a
        where a.expiresAt is not null
          and a.expiresAt < :now
          and a.status not in (
              com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.VERIFIED,
              com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.REJECTED,
              com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.EXPIRED
          )
    """)
    List<AadhaarKycApplication> findExpiredApplications(
            @Param("now") LocalDateTime now
    );

    /* =====================================================
       FACE VERIFICATION ANALYTICS
       ===================================================== */

    List<AadhaarKycApplication>
        findByFaceVerificationConfidenceGreaterThanEqual(BigDecimal minConfidence);

    List<AadhaarKycApplication>
        findByFaceVerificationConfidenceBetween(
                BigDecimal minConfidence,
                BigDecimal maxConfidence
        );

    /* =====================================================
       SEARCH
       ===================================================== */

    @Query("""
        select a from AadhaarKycApplication a
        where lower(a.aadhaarName) like lower(concat('%', :name, '%'))
    """)
    List<AadhaarKycApplication> searchByAadhaarName(@Param("name") String name);

    @Query("""
        select a from AadhaarKycApplication a
        where lower(a.user.fullName) like lower(concat('%', :name, '%'))
    """)
    List<AadhaarKycApplication> searchByUserName(@Param("name") String name);

    @Query("""
        select a from AadhaarKycApplication a
        where a.referenceId like concat('%', :referenceId, '%')
    """)
    List<AadhaarKycApplication> searchByReferenceId(
            @Param("referenceId") String referenceId
    );

    /* =====================================================
       ANALYTICS
       ===================================================== */

    @Query("""
        select a.status, count(a)
        from AadhaarKycApplication a
        group by a.status
    """)
    List<Object[]> countApplicationsByStatus();

    @Query(value = """
        select
            date(created_at) as date,
            status,
            count(*) as count
        from aadhaar_kyc_applications
        where created_at between :start and :end
        group by date(created_at), status
        order by date desc
    """, nativeQuery = true)
    List<Object[]> getDailyApplicationStats(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /* =====================================================
       DUPLICATE AADHAAR DETECTION (HASH-BASED)
       ===================================================== */

    @Query("""
        select a1 from AadhaarKycApplication a1
        where exists (
            select 1 from AadhaarKycApplication a2
            where a2.aadhaarNumberHash = a1.aadhaarNumberHash
              and a2.user.id <> a1.user.id
              and a2.status =
                  com.aadhaarkyc.application.model.AadhaarKycApplication.ApplicationStatus.VERIFIED
        )
    """)
    List<AadhaarKycApplication> findPotentialDuplicateApplications();
}