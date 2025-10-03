package com.hisn.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Utility Class - فئة أدوات JWT
 * 
 * This utility class handles JWT token operations including generation,
 * validation, and extraction of claims.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Component
@Slf4j
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * Generate JWT token for user
     * توليد رمز JWT للمستخدم
     * 
     * @param userDetails User details
     * @return JWT token
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Generate JWT token with custom claims
     * توليد رمز JWT مع مطالبات مخصصة
     * 
     * @param userDetails User details
     * @param claims Custom claims
     * @return JWT token
     */
    public String generateToken(UserDetails userDetails, Map<String, Object> claims) {
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Generate JWT token for user ID
     * توليد رمز JWT لمعرف المستخدم
     * 
     * @param userId User ID
     * @param email User email
     * @param role User role
     * @return JWT token
     */
    public String generateToken(Long userId, String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        return createToken(claims, email);
    }

    /**
     * Create JWT token
     * إنشاء رمز JWT
     * 
     * @param claims Token claims
     * @param subject Token subject (username/email)
     * @return JWT token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Extract username from token
     * استخراج اسم المستخدم من الرمز
     * 
     * @param token JWT token
     * @return Username
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract user ID from token
     * استخراج معرف المستخدم من الرمز
     * 
     * @param token JWT token
     * @return User ID
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    /**
     * Extract role from token
     * استخراج الدور من الرمز
     * 
     * @param token JWT token
     * @return User role
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extract expiration date from token
     * استخراج تاريخ انتهاء الصلاحية من الرمز
     * 
     * @param token JWT token
     * @return Expiration date
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract specific claim from token
     * استخراج مطالبة محددة من الرمز
     * 
     * @param token JWT token
     * @param claimsResolver Claims resolver function
     * @return Claim value
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
     * استخراج جميع المطالبات من الرمز
     * 
     * @param token JWT token
     * @return All claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if token is expired
     * التحقق من انتهاء صلاحية الرمز
     * 
     * @param token JWT token
     * @return true if token is expired
     */
    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validate token
     * التحقق من صحة الرمز
     * 
     * @param token JWT token
     * @param userDetails User details
     * @return true if token is valid
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Validate token without user details
     * التحقق من صحة الرمز بدون تفاصيل المستخدم
     * 
     * @param token JWT token
     * @return true if token is valid
     */
    public Boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Error validating token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get signing key
     * الحصول على مفتاح التوقيع
     * 
     * @return Secret key
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Refresh token
     * تجديد الرمز
     * 
     * @param token Old token
     * @return New token
     */
    public String refreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            claims.setIssuedAt(new Date());
            claims.setExpiration(new Date(System.currentTimeMillis() + expiration));
            
            return Jwts.builder()
                    .setClaims(claims)
                    .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                    .compact();
        } catch (Exception e) {
            log.error("Error refreshing token: {}", e.getMessage());
            throw new RuntimeException("فشل في تجديد الرمز");
        }
    }

    /**
     * Get token expiration time in milliseconds
     * الحصول على وقت انتهاء صلاحية الرمز بالميلي ثانية
     * 
     * @return Expiration time in milliseconds
     */
    public Long getExpirationTime() {
        return expiration;
    }

    /**
     * Get remaining time until token expires
     * الحصول على الوقت المتبقي حتى انتهاء صلاحية الرمز
     * 
     * @param token JWT token
     * @return Remaining time in milliseconds
     */
    public Long getRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            long remainingTime = expiration.getTime() - System.currentTimeMillis();
            return Math.max(0, remainingTime);
        } catch (Exception e) {
            log.error("Error getting remaining time: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * Check if token needs refresh
     * التحقق من حاجة الرمز للتجديد
     * 
     * @param token JWT token
     * @return true if token needs refresh
     */
    public Boolean needsRefresh(String token) {
        try {
            long remainingTime = getRemainingTime(token);
            // Refresh if less than 1 hour remaining
            return remainingTime < 3600000; // 1 hour in milliseconds
        } catch (Exception e) {
            log.error("Error checking if token needs refresh: {}", e.getMessage());
            return true;
        }
    }
}
