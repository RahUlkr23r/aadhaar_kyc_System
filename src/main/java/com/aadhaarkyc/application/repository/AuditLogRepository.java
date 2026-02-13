package com.aadhaarkyc.application.repository;

import com.aadhaarkyc.application.model.AuditLog;
import com.aadhaarkyc.application.model.AadhaarKycApplication;
import com.aadhaarkyc.application.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;

// @Repository
// public interface AuditLogRepository extends
//         JpaRepository<AuditLog, String>,
//         JpaSpecificationExecutor<AuditLog> {

//     /* =====================================================
//        BASIC QUERIES
//        ===================================================== */

//     List<AuditLog> findByUser(User user);

//     List<AuditLog> findByAction(AuditLog.Action action);

//     List<AuditLog> findByPerformedBy(String performedBy);

//     /* =====================================================
//        KYC-RELATED AUDITS
//        ===================================================== */

//     List<AuditLog> findByKycApplication(AadhaarKycApplication application);

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.kycApplication.id = :applicationId
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findByKycApplicationId(@Param("applicationId") String applicationId);

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.kycApplication.referenceId = :referenceId
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findByKycReferenceId(@Param("referenceId") String referenceId);

//     /* =====================================================
//        TIME-BASED AUDITS
//        ===================================================== */

//     List<AuditLog> findByCreatedAtAfter(LocalDateTime from);

//     List<AuditLog> findByCreatedAtBefore(LocalDateTime to);

//     List<AuditLog> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

//     /* =====================================================
//        SECURITY & ADMIN EVENTS
//        ===================================================== */

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.action = 'SECURITY_ALERT'
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findSecurityAlerts();

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.action LIKE 'ADMIN_%'
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findAdminActions();

//     /* =====================================================
//        RESOURCE-BASED AUDITS
//        ===================================================== */

//     List<AuditLog> findByResourceType(String resourceType);

//     List<AuditLog> findByResourceId(String resourceId);

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.resourceType = :resourceType
//         AND a.resourceId = :resourceId
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findByResource(
//             @Param("resourceType") String resourceType,
//             @Param("resourceId") String resourceId
//     );

//     /* =====================================================
//        COMPLIANCE & FORENSICS
//        ===================================================== */

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.performedBy = :actor
//         AND a.createdAt BETWEEN :from AND :to
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findActionsByActorWithinPeriod(
//             @Param("actor") String actor,
//             @Param("from") LocalDateTime from,
//             @Param("to") LocalDateTime to
//     );

//     @Query("""
//         SELECT a FROM AuditLog a
//         WHERE a.user IS NOT NULL
//         AND a.createdAt BETWEEN :from AND :to
//         ORDER BY a.createdAt DESC
//     """)
//     List<AuditLog> findUserActivityTimeline(
//             @Param("from") LocalDateTime from,
//             @Param("to") LocalDateTime to
//     );

//     /* =====================================================
//        DASHBOARD & REPORTING
//        ===================================================== */

//     @Query("""
//         SELECT a.action, COUNT(a)
//         FROM AuditLog a
//         GROUP BY a.action
//     """)
//     List<Object[]> countByAction();

//     @Query("""
//         SELECT a.performedBy, COUNT(a)
//         FROM AuditLog a
//         GROUP BY a.performedBy
//         ORDER BY COUNT(a) DESC
//     """)
//     List<Object[]> countActionsByActor();



//     List<AuditLog> findAllByOrderByCreatedAtDesc();

// List<AuditLog> findByKycApplicationIdOrderByCreatedAtDesc(String kycId);

// List<AuditLog> findByUserIdOrderByCreatedAtDesc(String userId);

// }
@Repository
public interface AuditLogRepository extends
        JpaRepository<AuditLog, String>,
        JpaSpecificationExecutor<AuditLog> {

    /* =====================================================
       BASIC QUERIES
       ===================================================== */

    List<AuditLog> findByUser(User user);

    List<AuditLog> findByAction(AuditLog.Action action);

    List<AuditLog> findByPerformedBy(String performedBy);

    /* =====================================================
       KYC-RELATED AUDITS
       ===================================================== */

    List<AuditLog> findByKycApplication(AadhaarKycApplication application);

    List<AuditLog> findByKycApplicationIdOrderByCreatedAtDesc(String kycId);

    Page<AuditLog> findByKycApplicationId(
            String kycId,
            Pageable pageable
    );

    List<AuditLog> findByUserIdOrderByCreatedAtDesc(String userId);

    Page<AuditLog> findByUserId(
            String userId,
            Pageable pageable
    );
    @Query("""
    SELECT a.action, COUNT(a)
    FROM AuditLog a
    GROUP BY a.action
""")
List<Object[]> countByAction();

@Query("""
    SELECT a.severity, COUNT(a)
    FROM AuditLog a
    GROUP BY a.severity
""")
List<Object[]> countBySeverity();


    /* =====================================================
       TIME-BASED AUDITS
       ===================================================== */

    List<AuditLog> findByCreatedAtAfter(LocalDateTime from);

    List<AuditLog> findByCreatedAtBefore(LocalDateTime to);

    List<AuditLog> findByCreatedAtBetween(
            LocalDateTime from,
            LocalDateTime to
    );

    /* =====================================================
       SECURITY & ADMIN EVENTS
       ===================================================== */

    @Query("""
        SELECT a FROM AuditLog a
        WHERE a.action = 'SECURITY_ALERT'
        ORDER BY a.createdAt DESC
    """)
    List<AuditLog> findSecurityAlerts();

    /* =====================================================
       RESOURCE-BASED AUDITS
       ===================================================== */

    List<AuditLog> findByResourceType(String resourceType);

    List<AuditLog> findByResourceId(String resourceId);

    /* =====================================================
       DASHBOARD & REPORTING
       ===================================================== */

    @Query("""
        SELECT a.action, COUNT(a)
        FROM AuditLog a
        GROUP BY a.action
    """)

    List<Object[]> countActionsByActor();

    /* =====================================================
       GLOBAL (ADMIN DASHBOARD)
       ===================================================== */

    List<AuditLog> findAllByOrderByCreatedAtDesc();

    Page<AuditLog> findAll(Pageable pageable);
}
