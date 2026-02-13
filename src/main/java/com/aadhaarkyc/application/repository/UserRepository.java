package com.aadhaarkyc.application.repository;

import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {

    /* ==================== BASIC QUERIES ==================== */
    
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    
    /* ==================== ROLE BASED ==================== */
    
    // Find users by role name
    List<User> findByRole_Name(Role.RoleName roleName);
    
    // Find users by multiple role names
    List<User> findByRole_NameIn(List<Role.RoleName> roleNames);
    
    // Check if user has role
    @Query("""
        SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
        FROM User u
        WHERE u.id = :userId AND u.role.name = :roleName
    """)
    boolean hasRole(
        @Param("userId") String userId,
        @Param("roleName") Role.RoleName roleName
    );
    
    /* ==================== STATUS ==================== */
    
    List<User> findByStatus(User.UserStatus status);
    
    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE'")
    List<User> findActiveUsers();
    
    /* ==================== SEARCH ==================== */
    
    @Query("""
        SELECT u FROM User u
        WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<User> searchByName(@Param("name") String name);
    
    /* ==================== ADVANCED SEARCH WITH PAGINATION ==================== */
    
    @Query("""
        SELECT u FROM User u WHERE 
        (:search IS NULL OR :search = '' OR 
        LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR 
        LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR 
        LOWER(u.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR 
        LOWER(u.id) LIKE LOWER(CONCAT('%', :search, '%'))) AND 
        (:role IS NULL OR u.role.name = :role) AND 
        (:status IS NULL OR u.status = :status) AND 
        (:emailVerified IS NULL OR u.emailVerified = :emailVerified) AND 
        (:phoneVerified IS NULL OR u.phoneVerified = :phoneVerified)
    """)
    Page<User> findUsersWithFilters(
        @Param("search") String search,
        @Param("role") Role.RoleName role,
        @Param("status") User.UserStatus status,
        @Param("emailVerified") Boolean emailVerified,
        @Param("phoneVerified") Boolean phoneVerified,
        Pageable pageable
    );
    
    /* ==================== DATE-BASED QUERIES ==================== */
    
    List<User> findByCreatedAtAfter(LocalDateTime date);
    List<User> findByCreatedAtBefore(LocalDateTime date);
    List<User> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<User> findByLastLoginAfter(LocalDateTime date);
    List<User> findByLastLoginBefore(LocalDateTime date);
    List<User> findByLastLoginBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /* ==================== VERIFICATION QUERIES ==================== */
    
    List<User> findByEmailVerified(Boolean emailVerified);
    List<User> findByPhoneVerified(Boolean phoneVerified);
    List<User> findByTwoFactorEnabled(Boolean twoFactorEnabled);
    
    /* ==================== SECURITY QUERIES ==================== */
    
    List<User> findByFailedLoginAttemptsGreaterThan(Integer minAttempts);
    
    @Query("""
        SELECT u FROM User u WHERE u.status = 'LOCKED' AND 
        u.accountLockedUntil > :currentTime
    """)
    List<User> findCurrentlyLockedAccounts(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("""
        SELECT u FROM User u WHERE u.status = 'LOCKED' AND 
        (u.accountLockedUntil IS NULL OR u.accountLockedUntil <= :currentTime)
    """)
    List<User> findExpiredLockedAccounts(@Param("currentTime") LocalDateTime currentTime);
    
    /* ==================== ANALYTICS QUERIES ==================== */
    
    @Query("SELECT u.status, COUNT(u) FROM User u GROUP BY u.status")
    List<Object[]> countUsersByStatus();
    
    @Query("SELECT " +
           "COUNT(u) as total_users, " +
           "SUM(CASE WHEN u.status = 'ACTIVE' THEN 1 ELSE 0 END) as active_users, " +
           "SUM(CASE WHEN u.emailVerified = true THEN 1 ELSE 0 END) as email_verified, " +
           "SUM(CASE WHEN u.phoneVerified = true THEN 1 ELSE 0 END) as phone_verified, " +
           "SUM(CASE WHEN u.twoFactorEnabled = true THEN 1 ELSE 0 END) as two_factor_enabled " +
           "FROM User u")
    Object[] getUserStats();
    
    /* ==================== BULK OPERATIONS ==================== */
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = :status WHERE u.id IN :userIds")
    int updateUserStatus(
        @Param("userIds") List<String> userIds, 
        @Param("status") User.UserStatus status
    );
    
    @Modifying
    @Transactional
    @Query("""
        UPDATE User u SET u.status = 'ACTIVE', u.accountLockedUntil = NULL, 
        u.failedLoginAttempts = 0 
        WHERE u.status = 'LOCKED' AND u.accountLockedUntil <= :currentTime
    """)
    int unlockExpiredAccounts(@Param("currentTime") LocalDateTime currentTime);
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedLoginAttempts = 0, u.accountLockedUntil = NULL WHERE u.id = :userId")
    int resetFailedAttempts(@Param("userId") String userId);
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 WHERE u.id = :userId")
    int incrementFailedAttempts(@Param("userId") String userId);
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = 'LOCKED', u.accountLockedUntil = :lockUntil WHERE u.id = :userId")
    int lockAccount(
        @Param("userId") String userId, 
        @Param("lockUntil") LocalDateTime lockUntil
    );
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :userId")
    int updateLastLogin(
        @Param("userId") String userId, 
        @Param("lastLogin") LocalDateTime lastLogin
    );
}