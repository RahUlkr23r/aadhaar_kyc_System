package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.model.SmsLog;
import com.aadhaarkyc.application.repository.SmsLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsLogService {
    
    private final SmsLogRepository smsLogRepository;
    
    @Transactional
    public void logSmsDelivery(String phone, String message, String smsType, String provider, 
                              boolean success, String providerResponse, long processingTime) {
        
        try {
            SmsLog smsLog = SmsLog.builder()
                .phone(phone)
                .message(message.length() > 500 ? message.substring(0, 500) : message)
                .smsType(smsType)
                .provider(provider)
                .success(success)
                .providerResponse(providerResponse)
                .processingTimeMs(processingTime)
                .sentAt(LocalDateTime.now())
                .build();
            
            smsLogRepository.save(smsLog);
            
        } catch (Exception e) {
            log.error("Failed to log SMS delivery: {}", e.getMessage());
            // Don't throw, as this shouldn't affect the main SMS sending
        }
    }
    
    public long getSmsCountToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return smsLogRepository.countBySentAtAfter(startOfDay);
    }
    
    public long getSuccessRateLast7Days() {
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long total = smsLogRepository.countBySentAtAfter(weekAgo);
        long successful = smsLogRepository.countBySentAtAfterAndSuccess(weekAgo, true);
        
        return total > 0 ? (successful * 100 / total) : 0;
    }
}