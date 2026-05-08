package com.rentalapp.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component   // Tells Spring to manage this class as a bean
public class JwtUtil {

    @Value("${jwt.secret}")        // Reads value from application.yaml
    private String secret;

    @Value("${jwt.expiration}")    // Reads value from application.yaml
    private long expiration;

    // Convert the secret string into a cryptographic key
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Generate a JWT token for a given email
    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)                    // Who this token belongs to
                .issuedAt(new Date())              // When it was created
                .expiration(new Date(
                        System.currentTimeMillis() + expiration
                ))                                 // When it expires (24hrs)
                .signWith(getSigningKey())         // Sign with our secret key
                .compact();                        // Build the token string
    }

    // Extract the email from a token
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    // Check if token is valid and not expired
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);  // Throws exception if invalid
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Parse and verify the token signature
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // Verify using our secret
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}