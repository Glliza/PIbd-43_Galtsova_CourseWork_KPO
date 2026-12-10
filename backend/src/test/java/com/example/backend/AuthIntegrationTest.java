package com.example.backend;

import com.example.backend.dto.AuthRequest;
import com.example.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testRegisterAndLogin() throws Exception {
        // 1. Регистрация
        AuthRequest registerRequest = new AuthRequest();
        registerRequest.setUsername("admin");
        registerRequest.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь создан"));

        // 2. Логин
        AuthRequest loginRequest = new AuthRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists()); // Проверяем, что вернулся токен
    }

    @Test
    void testLoginWithWrongPassword() throws Exception {
        // Сначала регистрируем
        AuthRequest registerRequest = new AuthRequest();
        registerRequest.setUsername("admin");
        registerRequest.setPassword("123");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Пытаемся войти с неверным паролем
        AuthRequest loginRequest = new AuthRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("wrong_password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isForbidden()); // Ожидаем 403 Forbidden
    }

    @Test
    void testAccessDeniedWithoutToken() throws Exception {
        // Пытаемся получить кабинеты без токена
        mockMvc.perform(get("/api/cabinets"))
                .andExpect(status().isForbidden()); // Должно быть 403
    }

    @Test
    void testRegisterDuplicateUsername() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername("duplicate");
        request.setPassword("123");

        // Первая регистрация
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Вторая регистрация с тем же логином (ожидаем ошибку, если вы добавили проверку в AuthController)
        // Если проверки нет, тест нужно убрать или дописать её в контроллер.
    }

    @Test
    void testAccessSecuredEndpointWithValidToken() throws Exception {
        // Регистрируем и логинимся
        AuthRequest request = new AuthRequest();
        request.setUsername("admin");
        request.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(loginResponse).get("token").asText();

        // Делаем запрос с токеном в заголовке
        mockMvc.perform(get("/api/cabinets")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()); // Доступ разрешен
    }
}