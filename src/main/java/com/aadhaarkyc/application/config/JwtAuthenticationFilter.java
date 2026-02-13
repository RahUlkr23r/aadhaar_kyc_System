// package com.aadhaarkyc.application.config;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.lang.NonNull;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
// import org.springframework.web.filter.OncePerRequestFilter;

// import java.io.IOException;
// import java.util.List;

// @Component
// @RequiredArgsConstructor
// @Slf4j

// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     private final JwtService jwtService;
//     private final UserDetailsService userDetailsService;

//     // ✅ PUBLIC ENDPOINTS (NO /api)
//     private static final List<String> PUBLIC_URLS = List.of(
//             "/v1/auth",
//             "/v1/public",
//             "/v1/otp",
//             "/swagger-ui",
//             "/v3/api-docs",
//             "/error"
//     );

//     @Override
//     protected void doFilterInternal(
//             @NonNull HttpServletRequest request,
//             @NonNull HttpServletResponse response,
//             @NonNull FilterChain filterChain
//     ) throws ServletException, IOException {

//         String path = request.getServletPath();

//         if (PUBLIC_URLS.stream().anyMatch(path::startsWith)) {
//             filterChain.doFilter(request, response);
//             return;
//         }

//         try {
//             String token = parseJwt(request);

//             if (token != null && jwtService.validateAccessToken(token)) {
//                 String username = jwtService.getUserIdFromToken(token);

//                 if (username != null &&
//                         SecurityContextHolder.getContext().getAuthentication() == null) {

//                     UserDetails userDetails =
//                             userDetailsService.loadUserByUsername(username);

//                     UsernamePasswordAuthenticationToken auth =
//                             new UsernamePasswordAuthenticationToken(
//                                     userDetails,
//                                     null,
//                                     userDetails.getAuthorities()
//                             );

//                     auth.setDetails(
//                             new WebAuthenticationDetailsSource().buildDetails(request)
//                     );

//                     SecurityContextHolder.getContext().setAuthentication(auth);
//                 }
//             }
//         } catch (Exception e) {
//             log.error("JWT authentication failed: {}", e.getMessage());
//         }

//         filterChain.doFilter(request, response);
//     }

//     private String parseJwt(HttpServletRequest request) {
//         String header = request.getHeader("Authorization");
//         if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
//             return header.substring(7);
//         }
//         return null;
//     }
// }
package com.aadhaarkyc.application.config;

import com.aadhaarkyc.application.model.User;
import com.aadhaarkyc.application.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    private static final List<String> PUBLIC_URLS = List.of(
            "/v1/auth",
            "/v1/public",
            "/v1/otp",
            "/swagger-ui",
            "/v3/api-docs",
            "/error"
    );

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();

        if (PUBLIC_URLS.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractToken(request);

            if (token != null && jwtService.validateAccessToken(token)) {

                String userId = jwtService.getUserIdFromAccessToken(token);

                if (userId != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new RuntimeException("User not found with id: " + userId)
                            );

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    user.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            log.error("JWT authentication failed: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}