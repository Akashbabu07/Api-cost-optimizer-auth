package com.example.auth.service;

import com.example.auth.entity.RefreshToken;
import com.example.auth.entity.User;
import com.example.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    @Transactional
    public RefreshToken createToken(User user) {

        repository.deleteByUser(user);

        String rawToken =
                UUID.randomUUID().toString();

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(hashToken(rawToken))
                .expiryDate(
                        Instant.now()
                                .plusSeconds(7L * 24 * 60 * 60)
                )
                .build();

        repository.save(token);

        token.setToken(rawToken);

        return token;
    }

    public RefreshToken verifyToken(String token) {

        RefreshToken refreshToken =
                repository.findByToken(
                                hashToken(token)
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid refresh token"
                                ));

        if (refreshToken.getExpiryDate()
                .isBefore(Instant.now())) {

            repository.delete(refreshToken);

            throw new IllegalArgumentException(
                    "Refresh token expired"
            );
        }

        return refreshToken;
    }

    @Transactional
    public void deleteToken(String token) {

        repository.deleteByToken(
                hashToken(token)
        );
    }

    public RefreshToken createOrUpdate(
            User user,
            String token,
            Instant expiryDate) {

        Optional<RefreshToken> existingToken =
                repository.findByUser(user);

        if (existingToken.isPresent()) {

            RefreshToken rt =
                    existingToken.get();

            rt.setToken(
                    hashToken(token)
            );

            rt.setExpiryDate(expiryDate);

            repository.save(rt);

            rt.setToken(token);

            return rt;
        }

        RefreshToken newToken =
                RefreshToken.builder()
                        .user(user)
                        .token(
                                hashToken(token)
                        )
                        .expiryDate(expiryDate)
                        .build();

        repository.save(newToken);

        newToken.setToken(token);

        return newToken;
    }

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            byte[] hash =
                    digest.digest(
                            token.getBytes()
                    );

            return HexFormat.of()
                    .formatHex(hash);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to hash token",
                    e
            );
        }
    }
}