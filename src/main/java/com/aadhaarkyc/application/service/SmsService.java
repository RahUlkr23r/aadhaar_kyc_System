package com.aadhaarkyc.application.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.PostConstruct;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {
    
    // ==================== PROVIDER CONFIGURATION ====================
    
    @Value("${app.sms.provider:twilio}")
    private String smsProvider;
    
    @Value("${app.sms.enabled:true}")
    private boolean smsEnabled;
    
    @Value("${app.sms.test-mode:false}")
    private boolean testMode;
    
    @Value("${app.sms.test-phone:+919876543210}")
    private String testPhone;
    
    @Value("${app.sms.country-code:91}")
    private String countryCode;
    
    // ==================== TWILIO CONFIGURATION ====================
    
    @Value("${app.sms.twilio.account-sid:#{null}}")
    private String twilioAccountSid;
    
    @Value("${app.sms.twilio.auth-token:#{null}}")
    private String twilioAuthToken;
    
    @Value("${app.sms.twilio.phone-number:#{null}}")
    private String twilioPhoneNumber;
    
    // ==================== AWS SNS CONFIGURATION ====================
    
    @Value("${app.sms.aws.access-key:#{null}}")
    private String awsAccessKey;
    
    @Value("${app.sms.aws.secret-key:#{null}}")
    private String awsSecretKey;
    
    @Value("${app.sms.aws.region:ap-south-1}")
    private String awsRegion;
    
    // ==================== FAST2SMS CONFIGURATION ====================
    
    @Value("${app.sms.fast2sms.api-key:#{null}}")
    private String fast2smsApiKey;
    
    @Value("${app.sms.fast2sms.route:qt}")
    private String fast2smsRoute;
    
    @Value("${app.sms.fast2sms.sender-id:FSTSMS}")
    private String fast2smsSenderId;
    
    // ==================== MSG91 CONFIGURATION ====================
    
    @Value("${app.sms.msg91.auth-key:#{null}}")
    private String msg91AuthKey;
    
    @Value("${app.sms.msg91.sender-id:#{null}}")
    private String msg91SenderId;
    
    @Value("${app.sms.msg91.route:4}")
    private String msg91Route;
    
    // ==================== GENERAL CONFIGURATION ====================
    
    @Value("${app.company-name:Aadhaar KYC Solutions}")
    private String companyName;
    
    @Value("${app.support-phone:+912212345678}")
    private String supportPhone;
    
    private final RestTemplate restTemplate;
    private final SmsLogService smsLogService;
    
    // ==================== INITIALIZATION ====================
    
    @PostConstruct
    public void init() {
        if ("twilio".equalsIgnoreCase(smsProvider) && 
            twilioAccountSid != null && twilioAuthToken != null) {
            Twilio.init(twilioAccountSid, twilioAuthToken);
            log.info("Twilio SMS service initialized");
        }
        
        if ("aws".equalsIgnoreCase(smsProvider) && 
            awsAccessKey != null && awsSecretKey != null) {
            log.info("AWS SNS SMS service configured");
        }
        
        log.info("SMS Service initialized with provider: {}", smsProvider);
    }
    
    // ==================== VERIFICATION SMS ====================
    
    /**
     * Send verification OTP via SMS
     */
    public void sendVerificationSms(String phone, String otp) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Your Aadhaar KYC verification OTP is %s. Valid for 10 minutes. Do not share with anyone. - %s",
                otp, companyName
            );
            
            sendSms(formattedPhone, message, "VERIFICATION");
            log.info("Verification OTP sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send verification SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send verification SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send phone verification success notification
     */
    public void sendPhoneVerifiedSms(String phone, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your phone number has been successfully verified for Aadhaar KYC. Thank you! - %s",
                userName, companyName
            );
            
            sendSms(formattedPhone, message, "PHONE_VERIFIED");
            log.info("Phone verified SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send phone verified SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send phone verified SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send email verification OTP (SMS notification)
     */
    public void sendEmailVerificationSms(String phone, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, please check your email for verification OTP to complete your Aadhaar KYC registration. - %s",
                userName, companyName
            );
            
            sendSms(formattedPhone, message, "EMAIL_VERIFICATION_NOTIFY");
            log.info("Email verification notification SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send email verification SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send email verification SMS: " + e.getMessage());
        }
    }
    
    // ==================== PASSWORD & SECURITY SMS ====================
    
    /**
     * Send password reset OTP via SMS
     */
    public void sendPasswordResetSms(String phone, String otp, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your password reset OTP is %s. Valid for 15 minutes. Do not share with anyone. - %s",
                userName, otp, companyName
            );
            
            sendSms(formattedPhone, message, "PASSWORD_RESET");
            log.info("Password reset OTP sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send password reset SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send password reset SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send password changed confirmation
     */
    public void sendPasswordChangedSms(String phone, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your password has been changed successfully. If you didn't make this change, contact support immediately at %s. - %s",
                userName, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "PASSWORD_CHANGED");
            log.info("Password changed SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send password changed SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send password changed SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send suspicious activity alert
     */
    public void sendSuspiciousActivitySms(String phone, String userName, String activityType) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "ALERT: Suspicious %s detected on your Aadhaar KYC account. If this wasn't you, contact support at %s immediately. - %s",
                activityType, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "SUSPICIOUS_ACTIVITY");
            log.info("Suspicious activity SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send suspicious activity SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send suspicious activity SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send new device/login notification
     */
    public void sendNewLoginSms(String phone, String userName, String deviceInfo, String location) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, new login detected from %s in %s. If this wasn't you, contact support at %s. - %s",
                userName, deviceInfo, location, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "NEW_LOGIN");
            log.info("New login SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send new login SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send new login SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send account locked notification
     */
    public void sendAccountLockedSms(String phone, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your Aadhaar KYC account has been locked due to multiple failed attempts. It will auto-unlock in 30 minutes. Contact %s for help. - %s",
                userName, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "ACCOUNT_LOCKED");
            log.info("Account locked SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send account locked SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send account locked SMS: " + e.getMessage());
        }
    }
    
    // ==================== KYC APPLICATION SMS ====================
    
    /**
     * Send KYC application submitted confirmation
     */
    public void sendKycSubmittedSms(String phone, String userName, String referenceId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your KYC application #%s has been submitted successfully. We'll notify you once verified. - %s",
                userName, referenceId, companyName
            );
            
            sendSms(formattedPhone, message, "KYC_SUBMITTED");
            log.info("KYC submitted SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send KYC submitted SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send KYC submitted SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send KYC verification in progress notification
     */
    public void sendKycProcessingSms(String phone, String userName, String referenceId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your KYC application #%s is under verification. Estimated completion: 24-48 hours. - %s",
                userName, referenceId, companyName
            );
            
            sendSms(formattedPhone, message, "KYC_PROCESSING");
            log.info("KYC processing SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send KYC processing SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send KYC processing SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send KYC verification successful notification
     */
    public void sendKycVerifiedSms(String phone, String userName, String referenceId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "🎉 Congratulations %s! Your KYC application #%s has been verified successfully. You can now access all features. - %s",
                userName, referenceId, companyName
            );
            
            sendSms(formattedPhone, message, "KYC_VERIFIED");
            log.info("KYC verified SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send KYC verified SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send KYC verified SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send KYC verification failed/rejected notification
     */
    public void sendKycRejectedSms(String phone, String userName, String referenceId, String reason) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, your KYC application #%s requires attention. Reason: %s. Please login to your account for details. Contact: %s - %s",
                userName, referenceId, reason, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "KYC_REJECTED");
            log.info("KYC rejected SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send KYC rejected SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send KYC rejected SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send document upload reminder
     */
    public void sendDocumentReminderSms(String phone, String userName, String referenceId, List<String> missingDocs) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String missingDocsStr = String.join(", ", missingDocs);
            String message = String.format(
                "Reminder: Please upload %s for KYC application #%s. Upload within 48 hours to avoid cancellation. - %s",
                missingDocsStr, referenceId, companyName
            );
            
            sendSms(formattedPhone, message, "DOCUMENT_REMINDER");
            log.info("Document reminder SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send document reminder SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send document reminder SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send face verification OTP/instruction
     */
    public void sendFaceVerificationSms(String phone, String userName, String referenceId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, please complete face verification for KYC application #%s. Ensure good lighting and follow on-screen instructions. - %s",
                userName, referenceId, companyName
            );
            
            sendSms(formattedPhone, message, "FACE_VERIFICATION");
            log.info("Face verification SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send face verification SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send face verification SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send face verification success notification
     */
    public void sendFaceVerificationSuccessSms(String phone, String userName, String referenceId, double confidence) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, face verification for KYC application #%s completed successfully with %.0f%% confidence. Proceed to next step. - %s",
                userName, referenceId, confidence * 100, companyName
            );
            
            sendSms(formattedPhone, message, "FACE_VERIFICATION_SUCCESS");
            log.info("Face verification success SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send face verification success SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send face verification success SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send face verification failed notification
     */
    public void sendFaceVerificationFailedSms(String phone, String userName, String referenceId, String reason) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, face verification for KYC application #%s failed. Reason: %s. You can retry after 5 minutes. - %s",
                userName, referenceId, reason, companyName
            );
            
            sendSms(formattedPhone, message, "FACE_VERIFICATION_FAILED");
            log.info("Face verification failed SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send face verification failed SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send face verification failed SMS: " + e.getMessage());
        }
    }
    
    // ==================== TRANSACTION & PAYMENT SMS ====================
    
    /**
     * Send payment successful notification
     */
    public void sendPaymentSuccessSms(String phone, String userName, String referenceId, double amount, String transactionId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, payment of ₹%.2f for KYC application #%s is successful. Transaction ID: %s. - %s",
                userName, amount, referenceId, transactionId, companyName
            );
            
            sendSms(formattedPhone, message, "PAYMENT_SUCCESS");
            log.info("Payment success SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send payment success SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send payment success SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send payment failed notification
     */
    public void sendPaymentFailedSms(String phone, String userName, String referenceId, double amount, String reason) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, payment of ₹%.2f for KYC application #%s failed. Reason: %s. Please try again. - %s",
                userName, amount, referenceId, reason, companyName
            );
            
            sendSms(formattedPhone, message, "PAYMENT_FAILED");
            log.info("Payment failed SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send payment failed SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send payment failed SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send refund initiated notification
     */
    public void sendRefundInitiatedSms(String phone, String userName, double amount, String transactionId) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Hi %s, refund of ₹%.2f has been initiated. Transaction ID: %s. Amount will reflect in 5-7 business days. - %s",
                userName, amount, transactionId, companyName
            );
            
            sendSms(formattedPhone, message, "REFUND_INITIATED");
            log.info("Refund initiated SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send refund initiated SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send refund initiated SMS: " + e.getMessage());
        }
    }
    
    // ==================== GENERAL NOTIFICATION SMS ====================
    
    /**
     * Send welcome SMS after registration
     */
    public void sendWelcomeSms(String phone, String userName) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String message = String.format(
                "Welcome %s to %s! Your registration is successful. Complete KYC to access all features. Contact: %s - %s",
                userName, companyName, supportPhone, companyName
            );
            
            sendSms(formattedPhone, message, "WELCOME");
            log.info("Welcome SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send welcome SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send welcome SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send appointment reminder
     */
    public void sendAppointmentReminderSms(String phone, String userName, LocalDateTime appointmentTime, String location) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String formattedTime = appointmentTime.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
            String message = String.format(
                "Reminder: Your KYC appointment is scheduled for %s at %s. Please arrive 15 minutes early with original documents. - %s",
                formattedTime, location, companyName
            );
            
            sendSms(formattedPhone, message, "APPOINTMENT_REMINDER");
            log.info("Appointment reminder SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send appointment reminder SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send appointment reminder SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send system maintenance notification
     */
    public void sendMaintenanceSms(String phone, String userName, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            String start = startTime.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"));
            String end = endTime.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"));
            String message = String.format(
                "System Maintenance: %s services will be unavailable from %s to %s. We apologize for any inconvenience. - %s",
                companyName, start, end, companyName
            );
            
            sendSms(formattedPhone, message, "MAINTENANCE");
            log.info("Maintenance SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send maintenance SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send maintenance SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send custom SMS
     */
    public void sendCustomSms(String phone, String message, String smsType) {
        try {
            String formattedPhone = formatPhoneNumber(phone);
            sendSms(formattedPhone, message, smsType);
            log.info("Custom SMS sent to: {}", maskPhone(phone));
            
        } catch (Exception e) {
            log.error("Failed to send custom SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send custom SMS: " + e.getMessage());
        }
    }
    
    /**
     * Send bulk SMS to multiple recipients
     */
    public Map<String, Boolean> sendBulkSms(List<String> phones, String message, String smsType) {
        Map<String, Boolean> results = new HashMap<>();
        
        for (String phone : phones) {
            try {
                sendCustomSms(phone, message, smsType);
                results.put(phone, true);
            } catch (Exception e) {
                log.error("Failed to send bulk SMS to {}: {}", phone, e.getMessage());
                results.put(phone, false);
            }
            
            // Delay to avoid rate limiting
            try {
                Thread.sleep(100);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        
        long successCount = results.values().stream().filter(Boolean::booleanValue).count();
        log.info("Bulk SMS sending completed. Success: {}/{}", successCount, phones.size());
        
        return results;
    }
    
    // ==================== PROVIDER IMPLEMENTATIONS ====================
    
    /**
     * Main SMS sending method with provider selection
     */
    private void sendSms(String to, String message, String smsType) {
        if (!smsEnabled) {
            log.warn("SMS service is disabled. Skipping SMS to: {}", maskPhone(to));
            return;
        }
        
        // Use test phone in test mode
        if (testMode) {
            to = testPhone;
            log.info("Test mode: SMS redirected to test phone: {}", maskPhone(to));
        }
        
        String provider = smsProvider.toLowerCase();
        boolean success = false;
        String providerResponse = null;
        long startTime = System.currentTimeMillis();
        
        try {
            switch (provider) {
                case "twilio":
                    providerResponse = sendViaTwilio(to, message);
                    success = true;
                    break;
        
                    
                case "fast2sms":
                    providerResponse = sendViaFast2Sms(to, message);
                    success = true;
                    break;
                    
                case "msg91":
                    providerResponse = sendViaMsg91(to, message);
                    success = true;
                    break;
                    
                case "log-only":
                    // Log only, don't actually send
                    log.info("LOG-ONLY: Would send SMS to {}: {}", maskPhone(to), message);
                    providerResponse = "LOG_ONLY_MODE";
                    success = true;
                    break;
                    
                default:
                    throw new RuntimeException("Unsupported SMS provider: " + provider);
            }
            
            long processingTime = System.currentTimeMillis() - startTime;
            
            // Log SMS delivery
            smsLogService.logSmsDelivery(
                to, message, smsType, provider, success, providerResponse, processingTime
            );
            
            log.debug("SMS sent via {} to {} in {}ms", provider, maskPhone(to), processingTime);
            
        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            smsLogService.logSmsDelivery(
                to, message, smsType, provider, false, e.getMessage(), processingTime
            );
            throw e;
        }
    }
    
    /**
     * Send SMS via Twilio
     */
    private String sendViaTwilio(String to, String message) {
        if (twilioAccountSid == null || twilioAuthToken == null) {
            throw new RuntimeException("Twilio credentials not configured");
        }
        
        try {
            Message twilioMessage = Message.creator(
                new PhoneNumber(to),
                new PhoneNumber(twilioPhoneNumber),
                message
            ).create();
            
            return twilioMessage.getSid();
            
        } catch (Exception e) {
            log.error("Twilio SMS failed: {}", e.getMessage());
            throw new RuntimeException("Twilio SMS failed: " + e.getMessage());
        }
    }
    

    /**
     * Send SMS via Fast2SMS
     */
    private String sendViaFast2Sms(String to, String message) {
        if (fast2smsApiKey == null) {
            throw new RuntimeException("Fast2SMS API key not configured");
        }
        
        try {
            // Remove country code if present (Fast2SMS needs 10-digit Indian numbers)
            String cleanNumber = to.replace("+91", "").trim();
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("route", fast2smsRoute);
            requestBody.put("sender_id", fast2smsSenderId);
            requestBody.put("message", message);
            requestBody.put("language", "english");
            requestBody.put("flash", 0);
            requestBody.put("numbers", cleanNumber);
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("authorization", fast2smsApiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://www.fast2sms.com/dev/bulkV2",
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> body = response.getBody();
                if (body != null && Boolean.TRUE.equals(body.get("return"))) {
                    return "Fast2SMS: " + body.get("request_id");
                } else {
                    throw new RuntimeException("Fast2SMS API error: " + body);
                }
            } else {
                throw new RuntimeException("Fast2SMS HTTP error: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("Fast2SMS failed: {}", e.getMessage());
            throw new RuntimeException("Fast2SMS failed: " + e.getMessage());
        }
    }
    
    /**
     * Send SMS via MSG91
     */
    private String sendViaMsg91(String to, String message) {
        if (msg91AuthKey == null) {
            throw new RuntimeException("MSG91 Auth key not configured");
        }
        
        try {
            // Remove country code if present
            String cleanNumber = to.replace("+91", "").trim();
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("sender", msg91SenderId);
            requestBody.put("route", msg91Route);
            requestBody.put("country", "91"); // India
            requestBody.put("sms", List.of(Map.of(
                "message", message,
                "to", List.of(cleanNumber)
            )));
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("authkey", msg91AuthKey);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://api.msg91.com/api/v2/sendsms",
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> body = response.getBody();
                if (body != null && "success".equals(body.get("type"))) {
                    return "MSG91: " + body.get("message");
                } else {
                    throw new RuntimeException("MSG91 API error: " + body);
                }
            } else {
                throw new RuntimeException("MSG91 HTTP error: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("MSG91 failed: {}", e.getMessage());
            throw new RuntimeException("MSG91 failed: " + e.getMessage());
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Format phone number with country code
     */
    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("Phone number cannot be empty");
        }
        
        // Remove any non-digit characters
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        
        // Check if it's a valid Indian mobile number (10 digits)
        if (digitsOnly.length() == 10) {
            return "+91" + digitsOnly;
        }
        
        // Check if it already has country code
        if (digitsOnly.length() == 12 && digitsOnly.startsWith("91")) {
            return "+" + digitsOnly;
        }
        
        // Check if it has +91 prefix
        if (phone.startsWith("+91") && phone.length() == 13) {
            return phone;
        }
        
        throw new RuntimeException("Invalid phone number format: " + phone);
    }
    
    /**
     * Mask phone number for logging
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) {
            return phone;
        }
        
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 6) {
            return "******";
        }
        
        return "******" + digitsOnly.substring(digitsOnly.length() - 4);
    }
    
    /**
     * Validate phone number format
     */
    public boolean isValidPhoneNumber(String phone) {
        try {
            String formatted = formatPhoneNumber(phone);
            // Check if it's a valid Indian mobile number
            return formatted.matches("^\\+91[6-9]\\d{9}$");
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get SMS balance for the provider
     */
    public Map<String, Object> getSmsBalance() {
        Map<String, Object> balanceInfo = new HashMap<>();
        
        try {
            switch (smsProvider.toLowerCase()) {
                case "fast2sms":
                    balanceInfo = getFast2SmsBalance();
                    break;
                    
                case "msg91":
                    balanceInfo = getMsg91Balance();
                    break;
                    
                default:
                    balanceInfo.put("provider", smsProvider);
                    balanceInfo.put("message", "Balance check not supported for this provider");
            }
        } catch (Exception e) {
            balanceInfo.put("error", e.getMessage());
        }
        
        return balanceInfo;
    }
    
    private Map<String, Object> getFast2SmsBalance() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("authorization", fast2smsApiKey);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            "https://www.fast2sms.com/dev/wallet",
            HttpMethod.GET,
            entity,
            Map.class
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("provider", "Fast2SMS");
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> body = response.getBody();
            result.put("balance", body.get("wallet"));
            result.put("currency", "INR");
            result.put("timestamp", LocalDateTime.now());
        }
        
        return result;
    }
    
    private Map<String, Object> getMsg91Balance() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("authkey", msg91AuthKey);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            "https://api.msg91.com/api/balance.php?type=4",
            HttpMethod.GET,
            entity,
            Map.class
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("provider", "MSG91");
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            // MSG91 returns plain text response
            String responseBody = response.getBody().toString();
            try {
                double balance = Double.parseDouble(responseBody.trim());
                result.put("balance", balance);
                result.put("currency", "INR");
                result.put("timestamp", LocalDateTime.now());
            } catch (NumberFormatException e) {
                result.put("error", "Invalid balance response: " + responseBody);
            }
        }
        
        return result;
    }
}