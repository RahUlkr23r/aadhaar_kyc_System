// package com.aadhaarkyc.application.service;

// import com.aadhaarkyc.application.dto.*;

// public interface AadhaarKycService {

//     AadhaarKycResponse getCurrentUserKyc();

//     AadhaarKycResponse initiateKyc(AadhaarKycRequest request);

//     AadhaarKycResponse uploadDocuments(DocumentUploadRequest request);

//     AadhaarKycResponse verifyFace(FaceVerificationRequest request);

//     AadhaarKycResponse submitKyc();

//     AadhaarKycResponse verifyOtp(String otpValue);

//     String generateQrCode();
// }
// package com.aadhaarkyc.application.service;

// import com.aadhaarkyc.application.dto.*;

// public interface AadhaarKycService {

//     AadhaarKycResponse getCurrentUserKyc();

//     AadhaarKycResponse initiateKyc(AadhaarKycRequest request);

//     AadhaarKycResponse uploadDocuments(DocumentUploadRequest request);

//     AadhaarKycResponse verifyFace(FaceVerificationRequest request);

//     AadhaarKycResponse submitKyc();

//     AadhaarKycResponse verifyOtp(String otpValue);

//     String generateQrCode();
// }

package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.AadhaarKycClientDto;
import com.aadhaarkyc.application.dto.AadhaarKycRequest;
import com.aadhaarkyc.application.dto.AadhaarKycResponse;
import com.aadhaarkyc.application.dto.DocumentUploadRequest;
import com.aadhaarkyc.application.dto.FaceVerificationRequest;

public interface AadhaarKycService {

    AadhaarKycClientDto getClientConfig();

    AadhaarKycResponse getCurrentUserKyc();

    AadhaarKycResponse initiateKyc(AadhaarKycRequest request);

    AadhaarKycResponse uploadDocuments(DocumentUploadRequest request);

    AadhaarKycResponse verifyFace(FaceVerificationRequest request);

    AadhaarKycResponse submitKyc();

    AadhaarKycResponse verifyOtp(String otp);

    String generateQrCode();
    
}