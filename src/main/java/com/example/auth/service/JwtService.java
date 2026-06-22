package com.example.auth.service;

import com.example.auth.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    // =========================
    // ACCESS TOKEN (15 min)
    // =========================
    public String generateToken(User user) {

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
                .signWith(getKey())
                .compact();
    }

    // =========================
    // REFRESH TOKEN (7 days)
    // =========================
    public String generateRefreshToken(User user) {

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000))
                .signWith(getKey())
                .compact();
    }

    // =========================
    // REFRESH TOKEN EXPIRY (DB)
    // =========================
    public java.time.Instant getRefreshTokenExpiry() {
        return java.time.Instant.now().plusSeconds(7L * 24 * 60 * 60);
    }

    // =========================
    // SECRET KEY
    // =========================
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}