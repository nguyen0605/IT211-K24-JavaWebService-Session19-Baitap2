package com.example.bt2;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AttackSimulationRunner implements CommandLineRunner {
    private static final String DEMO_SECRET = "JWT_SECRET_KEY_demo_cho_bt2_it_nhat_32_byte";
    private static final String ATTACKER_SECRET = "attacker_secret_key_demo_hoan_toan_khac_123";

    @Override
    public void run(String... args) {
        SecureTokenService service = new SecureTokenService(DEMO_SECRET, java.time.Clock.systemUTC());
        String validToken = service.generateAccessToken("testUser");

        Instant issuedAt = service.readClaims(validToken).getIssuedAt().toInstant();
        Instant expiration = service.readClaims(validToken).getExpiration().toInstant();

        String forgedToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(Duration.ofMinutes(15))))
                .signWith(Keys.hmacShaKeyFor(ATTACKER_SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        System.out.println("=== BT2 - Mô phỏng Access Token bị lộ ===");
        System.out.println("Token hợp lệ của người dùng được hệ thống chấp nhận: " + service.validateToken(validToken));
        System.out.println("Token giả mạo bằng secret key sai bị từ chối: " + service.validateToken(forgedToken));
        System.out.println("Thời điểm phát hành token hợp lệ: " + issuedAt.atOffset(ZoneOffset.UTC));
        System.out.println("Thời điểm hết hạn token hợp lệ: " + expiration.atOffset(ZoneOffset.UTC));
        System.out.println("Thời gian sống token hợp lệ: " + Duration.between(issuedAt, expiration).toMinutes() + " phút");

        String environmentSecret = System.getenv("JWT_SECRET_KEY");
        if (environmentSecret == null || environmentSecret.isBlank()) {
            System.out.println("Lưu ý: môi trường hiện tại chưa đặt JWT_SECRET_KEY. Trong production phải đọc secret từ biến môi trường.");
        } else {
            System.out.println("Biến môi trường JWT_SECRET_KEY đã được cấu hình.");
        }
    }
}
