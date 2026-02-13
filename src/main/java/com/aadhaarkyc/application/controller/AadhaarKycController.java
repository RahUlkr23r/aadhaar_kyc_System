// package com.aadhaarkyc.application.controller;

// import com.aadhaarkyc.application.dto.*;
// import com.aadhaarkyc.application.service.AadhaarKycService;

// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.tags.Tag;

// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.validation.Valid;

// import lombok.RequiredArgsConstructor;

// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;

// @RestController
// @RequestMapping(value = "/v1/kyc", produces = MediaType.APPLICATION_JSON_VALUE)
// @RequiredArgsConstructor
// @Tag(name = "Aadhaar KYC", description = "Aadhaar KYC workflow APIs")
// @SecurityRequirement(name = "bearerAuth")
// public class AadhaarKycController {

//     private final AadhaarKycService kycService;

//     /* ================= GET CURRENT KYC STATUS ================= */

//     @GetMapping("/status")
//     @Operation(summary = "Get current user's KYC status")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> getStatus() {

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "KYC status fetched successfully",
//                         kycService.getCurrentUserKyc()
//                 )
//         );
//     }

//     /* ================= INITIATE KYC ================= */

//     @PostMapping("/initiate")
//     @Operation(summary = "Initiate Aadhaar KYC")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> initiateKyc(
//             @Valid @RequestBody AadhaarKycRequest request) {

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "KYC initiated successfully",
//                         kycService.initiateKyc(request)
//                 )
//         );
//     }

//     /* ================= UPLOAD DOCUMENTS ================= */

//     @PostMapping(
//             value = "/upload-documents",
//             consumes = MediaType.MULTIPART_FORM_DATA_VALUE
//     )
//     @Operation(summary = "Upload Aadhaar documents")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> uploadDocuments(
//             @ModelAttribute DocumentUploadRequest request,
//             HttpServletRequest httpRequest) {

//         request.setIpAddress(httpRequest.getRemoteAddr());
//         request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "Documents uploaded successfully",
//                         kycService.uploadDocuments(request)
//                 )
//         );
//     }

//     /* ================= FACE VERIFICATION (BROWSER AI) ================= */

//     @PostMapping(
//             value = "/verify-face",
//             consumes = MediaType.APPLICATION_JSON_VALUE
//     )
//     @Operation(summary = "Verify face using Browser AI results")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> verifyFace(
//             @Valid @RequestBody FaceVerificationRequest request,
//             HttpServletRequest httpRequest) {

//         request.setIpAddress(httpRequest.getRemoteAddr());
//         request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "Face verification processed successfully",
//                         kycService.verifyFace(request)
//                 )
//         );
//     }

//     /* ================= SUBMIT KYC (SEND OTP) ================= */

//     @PostMapping("/submit")
//     @Operation(summary = "Submit KYC and send OTP")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> submitKyc() {

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "OTP sent for KYC verification",
//                         kycService.submitKyc()
//                 )
//         );
//     }

//     /* ================= VERIFY OTP ================= */

//     @PostMapping("/verify-otp")
//     @Operation(summary = "Verify OTP and continue KYC")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<AadhaarKycResponse>> verifyOtp(
//             @RequestParam String otp) {

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "OTP verified successfully",
//                         kycService.verifyOtp(otp)
//                 )
//         );
//     }

//     /* ================= GENERATE QR CODE ================= */

//     @GetMapping("/qr-code")
//     @Operation(summary = "Generate QR code after KYC verification")
//     @PreAuthorize("hasRole('USER')")
//     public ResponseEntity<ApiResponse<String>> generateQrCode() {

//         return ResponseEntity.ok(
//                 ApiResponse.success(
//                         "QR code generated successfully",
//                         kycService.generateQrCode()
//                 )
//         );
//     }
// }

package com.aadhaarkyc.application.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aadhaarkyc.application.dto.AadhaarKycClientDto;
import com.aadhaarkyc.application.dto.AadhaarKycRequest;
import com.aadhaarkyc.application.dto.AadhaarKycResponse;
import com.aadhaarkyc.application.dto.ApiResponse;
import com.aadhaarkyc.application.dto.DocumentUploadRequest;
import com.aadhaarkyc.application.dto.FaceVerificationRequest;
import com.aadhaarkyc.application.service.AadhaarKycService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(value = "/v1/kyc", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Aadhaar KYC", description = "Aadhaar KYC workflow APIs")
@SecurityRequirement(name = "bearerAuth")
public class AadhaarKycController {

    private final AadhaarKycService kycService;

    /* ================= CLIENT CONFIG ================= */

    @GetMapping("/client-config")
    @Operation(summary = "Get KYC client config for Browser AI")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycClientDto>> getClientConfig(
            @AuthenticationPrincipal Object user) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Client config fetched",
                        kycService.getClientConfig()
                )
        );
    }

    /* ================= GET STATUS ================= */

    @GetMapping("/status")
    @Operation(summary = "Get current user's KYC status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> getStatus() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "KYC status fetched successfully",
                        kycService.getCurrentUserKyc()
                )
        );
    }

    /* ================= INITIATE ================= */

    @PostMapping("/initiate")
    @Operation(summary = "Initiate Aadhaar KYC")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> initiateKyc(
            @Valid @RequestBody AadhaarKycRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "KYC initiated successfully",
                        kycService.initiateKyc(request)
                )
        );
    }

    /* ================= UPLOAD DOCUMENTS ================= */

    @PostMapping(
            value = "/upload-documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Upload Aadhaar documents")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> uploadDocuments(
            @ModelAttribute DocumentUploadRequest request,
            HttpServletRequest httpRequest) {

        request.setIpAddress(httpRequest.getRemoteAddr());
        request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Documents uploaded successfully",
                        kycService.uploadDocuments(request)
                )
        );
    }

    /* ================= FACE VERIFICATION ================= */

    @PostMapping("/verify-face")
    @Operation(summary = "Verify face using Browser AI result")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> verifyFace(
            @Valid @RequestBody FaceVerificationRequest request,
            HttpServletRequest httpRequest) {

        request.setIpAddress(httpRequest.getRemoteAddr());
        request.setDeviceInfo(httpRequest.getHeader("User-Agent"));

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Face verification processed",
                        kycService.verifyFace(request)
                )
        );
    }

    /* ================= SUBMIT (OTP) ================= */

    @PostMapping("/submit")
    @Operation(summary = "Submit KYC and send OTP")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> submitKyc() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "OTP sent successfully",
                        kycService.submitKyc()
                )
        );
    }

    /* ================= VERIFY OTP ================= */

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP and complete KYC")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<AadhaarKycResponse>> verifyOtp(
            @RequestParam String otp) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "OTP verified successfully",
                        kycService.verifyOtp(otp)
                )
        );
    }

    /* ================= QR CODE ================= */

    @GetMapping("/qr-code")
    @Operation(summary = "Generate QR code after verification")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<String>> generateQrCode() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "QR code generated successfully",
                        kycService.generateQrCode()
                )
        );
    }
}