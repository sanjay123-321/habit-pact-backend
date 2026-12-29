package com.HabitPact.security;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtUtilTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-characters";
    private final JwtUtil jwt = new JwtUtil(SECRET, 60_000);

    @Test
    void readsBackTheUserId() {
        assertEquals(Optional.of(42L), jwt.readUserId(jwt.generateToken(42L)));
    }

    @Test
    void rejectsExpiredToken() {
        assertEquals(Optional.empty(), jwt.readUserId(new JwtUtil(SECRET, -1000).generateToken(42L)));
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        String forged = new JwtUtil("another-secret-that-is-32-characters-long", 60_000).generateToken(42L);
        assertEquals(Optional.empty(), jwt.readUserId(forged));
    }

    @Test
    void rejectsGarbage() {
        assertEquals(Optional.empty(), jwt.readUserId("not-a-token"));
    }
}
