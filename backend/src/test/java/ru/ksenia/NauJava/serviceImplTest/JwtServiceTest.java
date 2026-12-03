package ru.ksenia.NauJava.serviceImplTest;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import ru.ksenia.NauJava.security.JwtService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtServiceTest {
    private static final String SECRET = "test-secret-key-12345-0123456789qwerty";
    private final JwtService jwtService = new JwtService(SECRET, 3600000L);
    private final String email = "test@test.com";

    @Test
    void testGenerateAndExtractEmail() {
        String token = jwtService.generateToken(email);
        assertEquals(email, jwtService.extractEmail(token));
    }

    @Test
    void testExtractEmailRejectsExpiredToken() {
        JwtService expiredService = new JwtService(SECRET, -1000L);
        String token = expiredService.generateToken(email);
        assertThrows(ExpiredJwtException.class, () -> jwtService.extractEmail(token));
    }

    @Test
    void extractEmailRejectsTamperedToken() {
        String token = jwtService.generateToken(email) + "x";
        assertThrows(SignatureException.class, () -> jwtService.extractEmail(token));
    }
}
