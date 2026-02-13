package com.aadhaarkyc.application.repository;

import com.aadhaarkyc.application.model.SmsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SmsLogRepository extends JpaRepository<SmsLog, String> {
    
    List<SmsLog> findByPhone(String phone);
    
    List<SmsLog> findBySmsType(String smsType);
    
    List<SmsLog> findByProvider(String provider);
    
    List<SmsLog> findBySuccess(Boolean success);
    
    long countBySentAtAfter(LocalDateTime date);
    
    long countBySentAtAfterAndSuccess(LocalDateTime date, Boolean success);
    
    @Query("SELECT s.provider, COUNT(s) as total, " +
           "SUM(CASE WHEN s.success = true THEN 1 ELSE 0 END) as successful " +
           "FROM SmsLog s WHERE s.sentAt BETWEEN :startDate AND :endDate " +
           "GROUP BY s.provider")
    List<Object[]> getProviderStats(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT DATE(s.sentAt) as date, s.smsType, COUNT(s) as count " +
           "FROM SmsLog s WHERE s.sentAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(s.sentAt), s.smsType " +
           "ORDER BY date DESC")
    List<Object[]> getDailySmsStats(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}