package com.aadhaarkyc.application.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;


import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.email.sender-name:Aadhaar KYC Portal}")
    private String senderName;

    @Value("${app.frontend.base-url:http://localhost:3000}")
    private String frontendBaseUrl;

    @Value("${app.email.support-email:support@aadharkyc.com}")
    private String supportEmail;

    @Value("${app.email.company-name:Aadhaar KYC Solutions}")
    private String companyName;

    @Value("${app.email.company-address:123 KYC Street, Mumbai, Maharashtra - 400001}")
    private String companyAddress;

    @Value("${app.email.company-phone:+91-22-12345678}")
    private String companyPhone;

    @Value("${app.security.otp-expiry-minutes:10}")
    private int otpExpiryMinutes;

    /* =====================================================
       EMAIL VERIFICATION
       ===================================================== */

    @Async
    public void sendVerificationEmail(String to, String otp, String userName) {
        try {
            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("otp", otp);
            context.setVariable("expiryMinutes", otpExpiryMinutes);
            context.setVariable("companyName", companyName);
            context.setVariable("supportEmail", supportEmail);

            String html = templateEngine.process("email/verification-email", context);
            sendHtmlEmail(to, "Verify Your Email - Aadhaar KYC", html);

            log.info("Verification email sent to {}", to);
        } catch (Exception e) {
            log.error("Verification email failed for {}", to, e);
        }
    }

    /* =====================================================
       PASSWORD RESET
       ===================================================== */

    @Async
    public void sendPasswordResetEmail(
            String to,
            String resetToken,
            String otp,
            String userName
    ) {
        try {
            String resetLink = frontendBaseUrl + "/reset-password?token=" + resetToken;

            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("resetLink", resetLink);
            context.setVariable("otp", otp);
            context.setVariable("expiryMinutes", otpExpiryMinutes);
            context.setVariable("companyName", companyName);
            context.setVariable("supportEmail", supportEmail);

            String html = templateEngine.process("email/password-reset", context);
            sendHtmlEmail(to, "Reset Your Password - Aadhaar KYC", html);

            log.info("Password reset email sent to {}", to);
        } catch (Exception e) {
            log.error("Password reset email failed for {}", to, e);
        }
    }

    @Async
    public void sendPasswordChangedEmail(
            String to,
            String userName,
            String ipAddress,
            String deviceInfo
    ) {
        try {
            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("ipAddress", ipAddress);
            context.setVariable("deviceInfo", deviceInfo);
            context.setVariable("timestamp", LocalDateTime.now());
            context.setVariable("companyName", companyName);
            context.setVariable("supportEmail", supportEmail);

            String html = templateEngine.process("email/password-changed", context);
            sendHtmlEmail(to, "Password Changed Successfully", html);

        } catch (Exception e) {
            log.error("Password changed email failed for {}", to, e);
        }
    }

    /* =====================================================
       ACCOUNT SECURITY
       ===================================================== */

    @Async
    public void sendAccountLockedEmail(String to, String userName) {
        try {
            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("companyName", companyName);
            context.setVariable("supportEmail", supportEmail);
            context.setVariable("companyPhone", companyPhone);
            context.setVariable("unlockAfterMinutes", 30);

            String html = templateEngine.process("email/account-locked", context);
            sendHtmlEmail(to, "Account Locked - Aadhaar KYC", html);

        } catch (Exception e) {
            log.error("Account locked email failed for {}", to, e);
        }
    }

    /* =====================================================
       KYC EMAILS
       ===================================================== */

    @Async
    public void sendKycSubmittedEmail(String to, String userName, String referenceId) {
        try {
            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("referenceId", referenceId);
            context.setVariable("companyName", companyName);
            context.setVariable("supportEmail", supportEmail);

            String html = templateEngine.process("email/kyc-submitted", context);
            sendHtmlEmail(to, "KYC Submitted Successfully", html);

        } catch (Exception e) {
            log.error("KYC submitted email failed for {}", to, e);
        }
    }

    /* =====================================================
       GENERIC EMAIL SENDER
       ===================================================== */

    private void sendHtmlEmail(String to, String subject, String html)
            throws MessagingException, UnsupportedEncodingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                message,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                "UTF-8"
        );

        helper.setFrom(fromEmail, senderName);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);

        mailSender.send(message);
    }

    /* =====================================================
       ATTACHMENTS (OPTIONAL)
       ===================================================== */

    @Async
    public void sendHtmlEmailWithAttachments(
            String to,
            String subject,
            String htmlContent,
            Map<String, byte[]> attachments
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    "UTF-8"
            );

            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            if (attachments != null) {
                for (Map.Entry<String, byte[]> entry : attachments.entrySet()) {
                    helper.addAttachment(
                            entry.getKey(),
                            new ByteArrayResource(entry.getValue())
                    );
                }
            }

            mailSender.send(message);
        } catch (Exception e) {
            log.error("Email with attachments failed for {}", to, e);
        }
    }
}
