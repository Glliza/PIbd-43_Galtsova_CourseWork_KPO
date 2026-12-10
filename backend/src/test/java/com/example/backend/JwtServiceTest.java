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
        // Создаем фейкового пользователя
        UserDetails userDetails = new User("admin", "123", new ArrayList<>());

        // Генерируем токен
        String token = jwtService.generateToken(userDetails);

        // Проверяем, что токен не пустой
        assertNotNull(token);
        assertFalse(token.isEmpty());

        // Проверяем, что из токена можно достать логин
        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("admin", extractedUsername);
    }

    @Test
    void testIsTokenValid() {
        UserDetails userDetails = new User("admin", "123", new ArrayList<>());
        String token = jwtService.generateToken(userDetails);

        // Токен должен быть валиден для этого пользователя
        assertTrue(jwtService.isTokenValid(token, userDetails));

        // Токен не должен быть валиден для другого пользователя
        UserDetails anotherUser = new User("other_user", "123", new ArrayList<>());
        assertFalse(jwtService.isTokenValid(token, anotherUser));
    }
}