
package com.aadhaarkyc.application.service;

import com.aadhaarkyc.application.dto.FaceVerificationRequest;
import com.aadhaarkyc.application.dto.FaceVerificationResponse;
import com.aadhaarkyc.application.model.AadhaarKycApplication;

public interface FaceLivenessService {

    /**
     * Browser AI sends final metrics.
     * Backend validates + updates KYC state.
     */
    FaceVerificationResponse verifyFaceLiveness(
            FaceVerificationRequest request,
            AadhaarKycApplication application,
            String userId
    );
}