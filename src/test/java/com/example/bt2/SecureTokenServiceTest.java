package com.example.bt2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.api.Test;

class SecureTokenServiceTest {
    private static final String SECRET = "JWT_SECRET_KEY_demo_cho_bt2_it_nhat_32_byte";
    private static final String ATTACKER_SECRET = "attacker_secret_key_demo_hoan_toan_khac_123";

    @Test
    void tokenHopLePhaiHetHanDung15Phut() {
        Instant fixedNow = Instant.parse("2026-06-23T00:00:00Z");
        SecureTokenService service = new SecureTokenService(SECRET, Clock.fixed(fixedNow, ZoneOffset.UTC));

        String token = service.generateAccessToken("student");
        Instant expiration = service.readClaims(token).getExpiration().toInstant();

        assertEquals(Duration.ofMinutes(15), Duration.between(fixedNow, expiration));
        assertTrue(service.validateToken(token, fixedNow.plus(Duration.ofMinutes(14)).plusSeconds(59)));
        assertFalse(service.validateToken(token, fixedNow.plus(Duration.ofMinutes(15)).plusSeconds(1)));
    }

    @Test
    void tokenGiaMaoBangSecretKhacPhaiBiTuChoi() {
        SecureTokenService service = new SecureTokenService(SECRET, Clock.systemUTC());
        String forgedToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(Duration.ofMinutes(15))))
                .signWith(Keys.hmacShaKeyFor(ATTACKER_SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        assertFalse(service.validateToken(forgedToken));
    }

    @Test
    void secretQuaNganPhaiBiTuChoi() {
        assertThrows(IllegalArgumentException.class, () -> new SecureTokenService("secret-qua-ngan", Clock.systemUTC()));
    }
}
