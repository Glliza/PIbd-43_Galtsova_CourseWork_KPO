package com.example.backend;

import com.example.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void testGenerateTokenAndExtractUsername() {
        UserDetails userDetails = new User("admin", "123", new ArrayList<>());

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("admin", extractedUsername);
    }

    @Test
    void testIsTokenValid() {
        UserDetails userDetails = new User("admin", "123", new ArrayList<>());
        String token = jwtService.generateToken(userDetails);

        assertTrue(jwtService.isTokenValid(token, userDetails));

        UserDetails anotherUser = new User("other_user", "123", new ArrayList<>());
        assertFalse(jwtService.isTokenValid(token, anotherUser));
    }
}