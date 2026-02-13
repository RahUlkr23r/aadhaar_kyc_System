package com.aadhaarkyc.application.model;
import com.aadhaarkyc.application.exception.TooManyRequestsException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.aadhaarkyc.application.service.RateLimiterService;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws java.io.IOException, jakarta.servlet.ServletException {

        String ip = request.getRemoteAddr();
        String path = request.getRequestURI();

        // 🔐 Login protection
        if (path.contains("/auth/login")) {
            check(ip, "LOGIN", 100, 600);
        }

        // 🔐 OTP protection
        if (path.contains("/verify")) {
            check(ip, "OTP", 3, 300);
        }

        // 🔐 Face verification
        if (path.contains("/verify-face")) {
            check(ip, "FACE", 3, 600);
        }

        // 🔐 Admin APIs
        if (path.contains("/admin")) {
            check(ip, "ADMIN", 100, 60);
        }

        filterChain.doFilter(request, response);
    }

    private void check(String ip, String type, int limit, int duration) {
        String key = "rl:" + type + ":" + ip;
        if (!rateLimiterService.isAllowed(key, limit, duration)) {
            throw new TooManyRequestsException(
                    "Too many requests. Please try again later."
            );
        }
    }
}
