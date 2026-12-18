package com.bbsrexplore.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "unit-test-jwt-secret-key-bbsr-explore-at-least-32-bytes";

    private User buildUser(Long id, String username, String email) {
        User user = new User();
        user.setUserId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash("$2a$10$hashedPasswordValue");
        user.setFullName("Test User");
        user.setRole(new Role("USER", "Standard user"));
        return user;
    }

    @Test
    void constructor_shortSecret_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 3600000L));
    }

    @Test
    void generateAndValidateToken_matchingUser_returnsTrue() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L);
        User user = buildUser(1L, "satyam", "satyam@bbsrexplore.com");
        CustomUserDetails userDetails = new CustomUserDetails(user);

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("satyam@bbsrexplore.com", jwtService.extractSubject(token));
        assertTrue(jwtService.extractExpiration(token).isAfter(Instant.now()));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValid_differentUser_returnsFalse() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L);
        User owner = buildUser(1L, "owner", "owner@bbsrexplore.com");
        User other = buildUser(2L, "other", "other@bbsrexplore.com");

        String token = jwtService.generateToken(owner);

        assertFalse(jwtService.isTokenValid(token, new CustomUserDetails(other)));
    }

    @Test
    void isTokenValid_expiredToken_throwsExpiredJwtException() {
        JwtService expiredJwtService = new JwtService(TEST_SECRET, -1000L);
        User user = buildUser(1L, "expired", "expired@bbsrexplore.com");
        CustomUserDetails userDetails = new CustomUserDetails(user);

        String token = expiredJwtService.generateToken(user);

        assertThrows(
                ExpiredJwtException.class,
                () -> expiredJwtService.isTokenValid(token, userDetails));
    }

    @Test
    void tokenBlacklistService_revokesUntilExpiration() {
        TokenBlacklistService blacklistService = new TokenBlacklistService();

        blacklistService.blacklist("active-token", Instant.now().plusSeconds(300));
        blacklistService.blacklist("expired-token", Instant.now().minusSeconds(10));

        assertTrue(blacklistService.isBlacklisted("active-token"));
        assertFalse(blacklistService.isBlacklisted("expired-token"));
        assertFalse(blacklistService.isBlacklisted("unknown-token"));
    }
}
