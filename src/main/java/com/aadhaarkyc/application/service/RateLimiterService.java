package com.aadhaarkyc.application.service;

public interface RateLimiterService {
    boolean isAllowed(String key, int limit, int durationSeconds);
}
