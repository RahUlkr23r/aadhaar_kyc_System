package com.aadhaarkyc.application.config;

import com.aadhaarkyc.application.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {
    
  
    @Value("${jwt.secret-key}")
    private String jwtSecret;

    @Value("${jwt.access-token-expiration-ms}")
    private Long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration-ms}")
    private Long refreshTokenExpiration;

    @Value("${jwt.password-reset-expiration-ms}")
    private Long passwordResetExpiration;

    @Value("${jwt.email-verification-expiration-ms}")
    private Long emailVerificationExpiration;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    private final RedisTemplate<String, String> redisTemplate;
    
    // ==================== KEY MANAGEMENT ====================
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // Pad the key to at least 256 bits (32 bytes) for HS256
            byte[] paddedKey = new byte[32];
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
            keyBytes = paddedKey;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    // ==================== ACCESS TOKEN GENERATION ====================
    
    /**
     * Generate access token for authenticated user
     */
    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        claims.put("phone", user.getPhone());
        claims.put("fullName", user.getFullName());
        claims.put("roles", List.of(user.getRole().getName().name()));
           
        claims.put("emailVerified", user.getEmailVerified());
        claims.put("phoneVerified", user.getPhoneVerified());
        claims.put("tokenType", "ACCESS");
        claims.put("jti", UUID.randomUUID().toString());
        
        return Jwts.builder()
            .header().type("JWT").and()
            .claims(claims)
            .subject(user.getEmail())
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
    }
    
    /**
     * Generate access token from UserDetails
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList()));
        claims.put("tokenType", "ACCESS");
        claims.put("jti", UUID.randomUUID().toString());
        
        return Jwts.builder()
            .claims(claims)
            .subject(userDetails.getUsername())
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
    }
    
    // ==================== REFRESH TOKEN GENERATION ====================
    
    /**
     * Generate refresh token with storage in Redis
     */
    public String generateRefreshToken(User user) {
        String refreshTokenId = UUID.randomUUID().toString();
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("tokenType", "REFRESH");
        claims.put("jti", refreshTokenId);
        
        String refreshToken = Jwts.builder()
            .claims(claims)
            .subject(user.getId())
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
        
        // Store refresh token in Redis with expiry
        String redisKey = "refresh_token:" + user.getId() + ":" + refreshTokenId;
        redisTemplate.opsForValue().set(
            redisKey,
            "valid",
            refreshTokenExpiration,
            TimeUnit.MILLISECONDS
        );
        
        return refreshToken;
    }
    
    // ==================== SPECIAL PURPOSE TOKENS ====================
    
    /**
     * Generate password reset token
     */
    public String generatePasswordResetToken(User user) {
        String tokenId = UUID.randomUUID().toString();
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("tokenType", "PASSWORD_RESET");
        claims.put("jti", tokenId);
        
        String resetToken = Jwts.builder()
            .claims(claims)
            .subject(user.getEmail())
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + passwordResetExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
        
        // Store reset token in Redis
        redisTemplate.opsForValue().set(
            "reset_token:" + tokenId,
            user.getId(),
            passwordResetExpiration,
            TimeUnit.MILLISECONDS
        );
        
        return resetToken;
    }
    
    /**
     * Generate email verification token
     */
    public String generateEmailVerificationToken(User user) {
        String tokenId = UUID.randomUUID().toString();
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("tokenType", "EMAIL_VERIFICATION");
        claims.put("jti", tokenId);
        
        String verificationToken = Jwts.builder()
            .claims(claims)
            .subject(user.getEmail())
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + emailVerificationExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
        
        // Store verification token in Redis
        redisTemplate.opsForValue().set(
            "email_verify:" + tokenId,
            user.getId(),
            emailVerificationExpiration,
            TimeUnit.MILLISECONDS
        );
        
        return verificationToken;
    }
    
    // ==================== TOKEN VALIDATION ====================
    
    /**
     * Validate access token
     */
    public boolean validateAccessToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            boolean isAccessToken = "ACCESS".equals(claims.get("tokenType"));
            boolean notExpired = !claims.getExpiration().before(new Date());
            boolean notBlacklisted = !isTokenBlacklisted(token);
            
            return isAccessToken && notExpired && notBlacklisted;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Access token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate refresh token
     */
    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            boolean isRefreshToken = "REFRESH".equals(claims.get("tokenType"));
            boolean notExpired = !claims.getExpiration().before(new Date());
            boolean notBlacklisted = !isRefreshTokenBlacklisted(token);
            
            // Check if token exists in Redis
            if (isRefreshToken && notExpired) {
                String userId = claims.getSubject();
                String tokenId = claims.get("jti", String.class);
                String redisKey = "refresh_token:" + userId + ":" + tokenId;
                return Boolean.TRUE.equals(redisTemplate.hasKey(redisKey));
            }
            
            return isRefreshToken && notExpired && notBlacklisted;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Refresh token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate password reset token
     */
    public boolean validatePasswordResetToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            boolean isResetToken = "PASSWORD_RESET".equals(claims.get("tokenType"));
            boolean notExpired = !claims.getExpiration().before(new Date());
            
            if (isResetToken && notExpired) {
                String tokenId = claims.get("jti", String.class);
                return Boolean.TRUE.equals(redisTemplate.hasKey("reset_token:" + tokenId));
            }
            
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Password reset token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate email verification token
     */
    public boolean validateEmailVerificationToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            boolean isVerificationToken = "EMAIL_VERIFICATION".equals(claims.get("tokenType"));
            boolean notExpired = !claims.getExpiration().before(new Date());
            
            if (isVerificationToken && notExpired) {
                String tokenId = claims.get("jti", String.class);
                return Boolean.TRUE.equals(redisTemplate.hasKey("email_verify:" + tokenId));
            }
            
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Email verification token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    // ==================== TOKEN BLACKLISTING ====================
    
    /**
     * Blacklist an access token
     */
    public void blacklistAccessToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Date expiry = claims.getExpiration();
            long ttl = expiry.getTime() - System.currentTimeMillis();
            
            if (ttl > 0) {
                String tokenId = claims.get("jti", String.class);
                redisTemplate.opsForValue().set(
                    "blacklist:access:" + tokenId,
                    token,
                    ttl,
                    TimeUnit.MILLISECONDS
                );
                log.debug("Access token blacklisted: {}", tokenId);
            }
        } catch (JwtException e) {
            log.warn("Failed to blacklist access token: {}", e.getMessage());
        }
    }
    
    /**
     * Blacklist a refresh token
     */
    public void blacklistRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Date expiry = claims.getExpiration();
            long ttl = expiry.getTime() - System.currentTimeMillis();
            
            if (ttl > 0) {
                // Add to blacklist
                String tokenId = claims.get("jti", String.class);
                redisTemplate.opsForValue().set(
                    "blacklist:refresh:" + tokenId,
                    token,
                    ttl,
                    TimeUnit.MILLISECONDS
                );
                
                // Remove from valid refresh tokens
                String userId = claims.getSubject();
                redisTemplate.delete("refresh_token:" + userId + ":" + tokenId);
                
                log.debug("Refresh token blacklisted: {}", tokenId);
            }
        } catch (JwtException e) {
            log.warn("Failed to blacklist refresh token: {}", e.getMessage());
        }
    }
    
    /**
     * Invalidate password reset token
     */
    public void invalidatePasswordResetToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String tokenId = claims.get("jti", String.class);
            redisTemplate.delete("reset_token:" + tokenId);
            log.debug("Password reset token invalidated: {}", tokenId);
        } catch (JwtException e) {
            log.warn("Failed to invalidate password reset token: {}", e.getMessage());
        }
    }
    
    /**
     * Invalidate email verification token
     */
    public void invalidateEmailVerificationToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String tokenId = claims.get("jti", String.class);
            redisTemplate.delete("email_verify:" + tokenId);
            log.debug("Email verification token invalidated: {}", tokenId);
        } catch (JwtException e) {
            log.warn("Failed to invalidate email verification token: {}", e.getMessage());
        }
    }
    
    /**
     * Invalidate all user tokens (on password change, etc.)
     */
    public void invalidateUserTokens(String userId) {
        // Invalidate all user's refresh tokens
        var keys = redisTemplate.keys("refresh_token:" + userId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("Invalidated all refresh tokens for user: {}", userId);
        }
        
        // Could also blacklist all access tokens for this user
        // This would require tracking user ID in access token claims
    }
    
    // ==================== CLAIM EXTRACTION ====================
    
    public String getUsernameFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public String getUserIdFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userId", String.class);
    }
    
    public String getUserIdFromRefreshToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public String getEmailFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("email", String.class);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", List.class);
    }
    
    public String getTokenId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("jti", String.class);
    }
    
    public Date getExpirationDateFromToken(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public LocalDateTime getExpirationLocalDateTime(String token) {
        Date expiration = getExpirationDateFromToken(token);
        return expiration.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime();
    }
    
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
    
    // ==================== BLACKLIST CHECKING ====================
    
    private boolean isTokenBlacklisted(String token) {
        try {
            String tokenId = getTokenId(token);
            return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:access:" + tokenId));
        } catch (JwtException e) {
            return true; // If we can't parse it, treat as invalid
        }
    }
    
    private boolean isRefreshTokenBlacklisted(String token) {
        try {
            String tokenId = getTokenId(token);
            return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:refresh:" + tokenId));
        } catch (JwtException e) {
            return true; // If we can't parse it, treat as invalid
        }
    }
    



    public String getUserIdFromAccessToken(String token) {
    Claims claims = extractAllClaims(token);

    // Extra safety: ensure token type
    String tokenType = claims.get("tokenType", String.class);
    if (!"ACCESS".equals(tokenType)) {
        throw new IllegalArgumentException("Not an access token");
    }

    return claims.get("userId", String.class);
}
    // ==================== TOKEN UTILITIES ====================
    
    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    /**
     * Get remaining token validity in seconds
     */
    public long getRemainingValiditySeconds(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return remaining > 0 ? remaining / 1000 : 0;
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * Extract all claims safely (for debugging/logging)
     */
    public Map<String, Object> extractAllClaimsSafe(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return new HashMap<>(claims);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
    
    // ==================== TOKEN CLEANUP ====================
    
    /**
     * Clean up expired tokens from Redis
     */
    public void cleanupExpiredTokens() {
        try {
            // Redis automatically expires keys, but we can clean up blacklisted tokens
            // that might still exist due to timing issues
            var blacklistedKeys = redisTemplate.keys("blacklist:*");
            if (blacklistedKeys != null && !blacklistedKeys.isEmpty()) {
                // Check each key's TTL and delete if expired
                for (String key : blacklistedKeys) {
                    Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
                    if (ttl != null && ttl <= 0) {
                        redisTemplate.delete(key);
                    }
                }
            }
            
            log.info("Token cleanup completed");
        } catch (Exception e) {
            log.error("Token cleanup failed: {}", e.getMessage());
        }
    }
    
    // ==================== TOKEN GENERATION FOR TESTS ====================
    
    /**
     * Generate a test token (for development/testing only)
     */
    public String generateTestToken(String username, List<String> roles, long expirationMs) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("tokenType", "ACCESS");
        claims.put("jti", UUID.randomUUID().toString());
        claims.put("test", true);
        
        return Jwts.builder()
            .claims(claims)
            .subject(username)
            .issuer(issuer)
            .audience().add(audience).and()
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
    }
}