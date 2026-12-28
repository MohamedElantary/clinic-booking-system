package com.clinic.clinic.security;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

    private static final String SECRET = "this-is-a-test-secret-key-with-32+chars!!";

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    void generateToken_thenExtractEmail_shouldReturnSameEmail() {
        String token = jwtService.generateToken("a@clinic.com", "PATIENT");

        assertEquals("a@clinic.com", jwtService.extractEmail(token));
    }

    @Test
    void generateToken_shouldContainRoleClaim() {
        String token = jwtService.generateToken("a@clinic.com", "DOCTOR");
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

        String role = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().get("role", String.class);

        assertEquals("DOCTOR", role);
    }

    @Test
    void isTokenValid_shouldReturnTrue_forFreshToken() {
        String token = jwtService.generateToken("a@clinic.com", "PATIENT");

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenPayloadIsTampered() {
        String token = jwtService.generateToken("a@clinic.com", "PATIENT");
        String[] parts = token.split("\\.");
        char[] payload = parts[1].toCharArray();
        payload[5] = payload[5] == 'A' ? 'B' : 'A';
        String tampered = parts[0] + "." + new String(payload) + "." + parts[2];

        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    void isTokenValid_shouldReturnFalse_forGarbageAndEmptyStrings() {
        assertFalse(jwtService.isTokenValid("not-a-token"));
        assertFalse(jwtService.isTokenValid(""));
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenTokenIsExpired() {
        JwtService expiredService = new JwtService(SECRET, -1_000);
        String token = expiredService.generateToken("a@clinic.com", "PATIENT");

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_shouldReturnFalse_whenSignedWithAnotherSecret() {
        JwtService other = new JwtService("another-secret-key-another-secret-key-123", 60_000);
        String token = other.generateToken("a@clinic.com", "ADMIN");

        assertFalse(jwtService.isTokenValid(token));
    }
}