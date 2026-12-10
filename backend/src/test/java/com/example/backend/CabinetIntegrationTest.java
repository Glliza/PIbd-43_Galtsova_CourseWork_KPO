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
import org.springframework.security.test.context.support.WithMockUser; // <--- ВАЖНО
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CabinetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CabinetRepository cabinetRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        cabinetRepository.deleteAll();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"}) // <--- АВТОРИЗАЦИЯ ДЛЯ ТЕСТА
    void testCreateAndGetCabinet() throws Exception {
        Cabinet cabinet = new Cabinet();
        cabinet.setName("Тестовый кабинет");
        cabinet.setCapacity(20);

        mockMvc.perform(post("/api/cabinets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cabinet)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Тестовый кабинет"));

        mockMvc.perform(get("/api/cabinets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteCabinet() throws Exception {
        Cabinet cabinet = new Cabinet();
        cabinet.setName("Удаляемый кабинет");
        cabinet = cabinetRepository.save(cabinet);

        mockMvc.perform(delete("/api/cabinets/" + cabinet.getId()))
                .andExpect(status().isOk());

        assert cabinetRepository.findAll().isEmpty();
    }
}