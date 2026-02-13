package com.aadhaarkyc.application.service;


import java.util.Map;

/**
 * QR Code Service
 * ------------------------
 * Responsible for:
 *  - Generating secure QR codes for verified Aadhaar KYC
 *  - Uploading QR images (Cloudinary / Base64)
 *  - Verifying QR code integrity
 */
public interface QrCodeService {

    /**
     * Generate a QR code for KYC verification
     *
     * @param data        Payload data to encode (safe fields only)
     * @param referenceId Unique KYC reference ID
     * @return QR code URL (Cloudinary) or Base64 string
     */
    String generateQrCode(Map<String, Object> data, String referenceId);

    /**
     * Generate QR code from plain content
     *
     * @param content     Raw content
     * @param referenceId Reference ID
     * @return QR code URL or Base64
     */
    default String generateQrCodeUrl(String content, String referenceId) {
        return generateQrCode(
                Map.of("content", content),
                referenceId
        );
    }

    /**
     * Verify QR code authenticity
     *
     * @param qrCodeUrl           QR image URL
     * @param expectedReferenceId Expected reference ID
     * @return true if valid, false otherwise
     */
    boolean verifyQrCode(String qrCodeUrl, String expectedReferenceId);
}
