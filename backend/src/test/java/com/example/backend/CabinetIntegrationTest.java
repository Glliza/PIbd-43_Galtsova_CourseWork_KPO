package com.example.backend;

import com.example.backend.entity.Cabinet;
import com.example.backend.repository.CabinetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CabinetIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // Имитация HTTP-клиента

    @Autowired
    private CabinetRepository cabinetRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        cabinetRepository.deleteAll(); // Очищаем БД перед каждым тестом
    }

    @Test
    void testCreateAndGetCabinet() throws Exception {
        Cabinet cabinet = new Cabinet();
        cabinet.setName("Тестовый кабинет");
        cabinet.setCapacity(20);

        // 1. Создаем кабинет через POST-запрос
        mockMvc.perform(post("/api/cabinets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cabinet)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Тестовый кабинет"));

        // 2. Получаем список кабинетов через GET-запрос
        mockMvc.perform(get("/api/cabinets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].name").value("Тестовый кабинет"));
    }

    @Test
    void testDeleteCabinet() throws Exception {
        // Сохраняем кабинет напрямую в БД
        Cabinet cabinet = new Cabinet();
        cabinet.setName("Удаляемый кабинет");
        cabinet = cabinetRepository.save(cabinet);

        // Отправляем DELETE-запрос
        mockMvc.perform(delete("/api/cabinets/" + cabinet.getId()))
                .andExpect(status().isOk());

        // Проверяем, что в БД пусто
        assert cabinetRepository.findAll().isEmpty();
    }
}