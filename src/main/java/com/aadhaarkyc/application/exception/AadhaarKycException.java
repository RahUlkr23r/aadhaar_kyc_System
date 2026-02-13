package com.aadhaarkyc.application.exception;

public class AadhaarKycException extends RuntimeException {

    public AadhaarKycException(String message) {
        super(message);
    }

    public AadhaarKycException(String message, Throwable cause) {
        super(message, cause);
    }
}
