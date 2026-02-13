
package com.aadhaarkyc.application.exception;

public class ResourceNotFoundException extends AadhaarKycException {

    public ResourceNotFoundException(String resource) {
        super(resource + " not found");
    }
}
