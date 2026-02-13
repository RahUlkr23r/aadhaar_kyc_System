package com.aadhaarkyc.application.service.impl;

import com.aadhaarkyc.application.service.QrCodeService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;

@Slf4j
@Service
public class QrCodeServiceImpl implements QrCodeService {

    private static final String IMAGE_FORMAT = "PNG";
    private static final String CLOUDINARY_FOLDER = "aadhaar_kyc/qr_codes";

    private final Cloudinary cloudinary;

    @Value("${qr.code.size:300}")
    private int qrSize;

    @Value("${qr.code.logo.enabled:true}")
    private boolean logoEnabled;

    @Value("${qr.code.logo.path:}")
    private String logoPath;

    @Value("${qr.code.cloudinary.upload:true}")
    private boolean uploadEnabled;

    public QrCodeServiceImpl(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /* =====================================================
       PUBLIC API
       ===================================================== */

    @Override
    public String generateQrCode(Map<String, Object> payload, String referenceId) {
        try {
            String content = buildQrPayload(payload, referenceId);

            BufferedImage qrImage = generateQrImage(content);

            if (logoEnabled) {
                qrImage = overlayLogo(qrImage);
            }

            return uploadEnabled
                    ? uploadQrToCloudinary(qrImage, referenceId)
                    : convertToBase64(qrImage);

        } catch (Exception ex) {
            log.error("QR generation failed | referenceId={}", referenceId, ex);
            throw new IllegalStateException("QR code generation failed");
        }
    }

    @Override
    public boolean verifyQrCode(String qrCodeUrl, String referenceId) {
        return qrCodeUrl != null && qrCodeUrl.contains(referenceId);
    }

    /* =====================================================
       QR IMAGE GENERATION
       ===================================================== */

    private BufferedImage generateQrImage(String content) throws WriterException {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix matrix = new MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                qrSize,
                qrSize,
                hints
        );

        BufferedImage image = new BufferedImage(qrSize, qrSize, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < qrSize; x++) {
            for (int y = 0; y < qrSize; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }

        return image;
    }

    /* =====================================================
       LOGO OVERLAY
       ===================================================== */

    private BufferedImage overlayLogo(BufferedImage qrImage) {
        if (logoPath == null || logoPath.isBlank()) {
            return qrImage;
        }

        try (InputStream logoStream = getClass().getResourceAsStream(logoPath)) {
            if (logoStream == null) {
                log.warn("QR logo not found at {}", logoPath);
                return qrImage;
            }

            BufferedImage logo = ImageIO.read(logoStream);
            int logoSize = qrSize / 5;

            Image scaledLogo = logo.getScaledInstance(
                    logoSize,
                    logoSize,
                    Image.SCALE_SMOOTH
            );

            Graphics2D g = qrImage.createGraphics();
            int x = (qrSize - logoSize) / 2;
            int y = (qrSize - logoSize) / 2;
            g.drawImage(scaledLogo, x, y, null);
            g.dispose();

            return qrImage;

        } catch (Exception e) {
            log.warn("Failed to apply logo on QR", e);
            return qrImage;
        }
    }

    /* =====================================================
       CLOUDINARY UPLOAD
       ===================================================== */

    private String uploadQrToCloudinary(BufferedImage image, String referenceId) throws Exception {
        byte[] bytes = imageToBytes(image);

        Map<?, ?> result = cloudinary.uploader().upload(
                bytes,
                ObjectUtils.asMap(
                        "folder", CLOUDINARY_FOLDER,
                        "public_id", referenceId,
                        "resource_type", "image",
                        "format", "png"
                )
        );

        return (String) result.get("secure_url");
    }

    /* =====================================================
       HELPERS
       ===================================================== */

    private byte[] imageToBytes(BufferedImage image) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, IMAGE_FORMAT, out);
            return out.toByteArray();
        }
    }

    private String convertToBase64(BufferedImage image) throws Exception {
        return "data:image/png;base64," +
                Base64.getEncoder().encodeToString(imageToBytes(image));
    }

    private String buildQrPayload(Map<String, Object> data, String referenceId) {
        StringBuilder sb = new StringBuilder();
        sb.append("{")
          .append("\"type\":\"AADHAAR_KYC\",")
          .append("\"referenceId\":\"").append(referenceId).append("\",");

        data.forEach((k, v) ->
                sb.append("\"").append(k).append("\":\"").append(v).append("\",")
        );

        sb.append("\"issuedAt\":\"").append(LocalDateTime.now()).append("\"")
          .append("}");

        return sb.toString();
    }
}
