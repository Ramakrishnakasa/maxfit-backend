package com.maxfit.maxfit.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JwtUtils: small helper to create and validate JWT tokens.
 * - Uses an HMAC key derived from a secret configured in application.properties
 * - Exposes methods to generate a token and to validate/parse claims
 */
@Component
public class JwtUtils {

    // Secret key from application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;

    // Token expiry (in ms)
    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    // 🔐 Create signing key from secret
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    // ✅ 1️⃣ Generate JWT token
    public String generateToken(String email, String role, Long userId) {

        return Jwts.builder()
                .setSubject(email)              // who this token belongs to
                .claim("role", role)            // ADMIN or USER
                .claim("userId", userId)        // optional, useful later
                .setIssuedAt(new Date())        // token creation time
                .setExpiration(
                        new Date(System.currentTimeMillis() + jwtExpirationMs)
                )                               // expiry time
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ 2️⃣ Extract email from token
    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    // ✅ 3️⃣ Extract role from token
    public String getRoleFromToken(String token) {
        return parseClaims(token).get("role", String.class);
    }

    // ✅ 4️⃣ Validate token
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 🔍 Internal method to read token
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}