// package com.aadhaarkyc.application.service;

// import java.util.Map;

// /**
//  * Face Verification Service
//  * Handles liveness detection and face matching
//  * Used in Aadhaar KYC flow
//  */
// public interface FaceVerificationService {

//     /**
//      * Verify face liveness and match
//      *
//      * @param videoUrl Recorded liveness video (blink / head movement)
//      * @param photoUrl Aadhaar / document photo
//      * @return verification result map
//      *
//      * Expected keys:
//      *  - confidence (Double)
//      *  - blinkDetected (Boolean)
//      *  - headMovementDetected (Boolean)
//      *  - livenessScore (Double)
//      *  - faceMatchScore (Double)
//      *  - verificationMethod (String)
//      */
//     Map<String, Object> verifyLiveness(String videoUrl, String photoUrl);
// }
