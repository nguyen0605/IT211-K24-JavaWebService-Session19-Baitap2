package com.example.bt2;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import javax.crypto.SecretKey;

public class SecureTokenService {
    static final Duration ACCESS_TOKEN_TTL = Duration.ofMillis(TimeUnit.MINUTES.toMillis(15));
    private static final int MIN_SECRET_LENGTH = 32;

    private final Clock clock;
    private final SecretKey signingKey;

    public SecureTokenService() {
        this(loadSecretFromEnvironment(), Clock.systemUTC());
    }

    public SecureTokenService(String secretKey, Clock clock) {
        validateSecret(secretKey);
        this.clock = clock;
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        Instant now = clock.instant();
        Instant expiry = now.plus(ACCESS_TOKEN_TTL);
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        return validateToken(token, clock.instant());
    }

    public boolean validateToken(String token, Instant validationTime) {
        try {
            readClaims(token, validationTime);
            return true;
        } catch (Exception exception) {
            System.out.println("Cảnh báo: token không hợp lệ hoặc đã bị giả mạo. Chi tiết: " + exception.getMessage());
            return false;
        }
    }

    public Claims readClaims(String token) {
        return readClaims(token, clock.instant());
    }

    public Claims readClaims(String token, Instant validationTime) {
        return Jwts.parser()
                .clock(() -> Date.from(validationTime))
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static String loadSecretFromEnvironment() {
        String secret = System.getenv("JWT_SECRET_KEY");
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Biến môi trường JWT_SECRET_KEY chưa được cấu hình.");
        }
        return secret;
    }

    private static void validateSecret(String secretKey) {
        Objects.requireNonNull(secretKey, "Secret key không được null.");
        if (secretKey.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_LENGTH) {
            throw new IllegalArgumentException("JWT secret key phải dài ít nhất 32 byte cho HS256.");
        }
    }
}
