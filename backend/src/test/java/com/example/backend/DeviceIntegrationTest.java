package com.example.backend;

import com.example.backend.dto.DeviceRequest;
import com.example.backend.entity.Cabinet;
import com.example.backend.entity.Device;
import com.example.backend.entity.DeviceStatus;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.repository.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin", roles = {"ADMIN"})
class DeviceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private CabinetRepository cabinetRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        deviceRepository.deleteAll();
        cabinetRepository.deleteAll();
    }

    @Test
    void testCreateDeviceAndGetIt() throws Exception {
        // Создаем кабинет напрямую в БД
        Cabinet cabinet = new Cabinet();
        cabinet.setName("101");
        cabinet.setCapacity(10);
        cabinet = cabinetRepository.save(cabinet);

        // Формируем запрос
        DeviceRequest request = new DeviceRequest();
        request.setName("Принтер HP");
        request.setStatus(DeviceStatus.IN_USE);
        request.setCabinetId(cabinet.getId());

        // Отправляем POST-запрос на создание
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Принтер HP"))
                .andExpect(jsonPath("$.inventoryNumber").exists());

        // Проверяем, что GET возвращает эту технику
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void testCannotCreateDeviceIfCabinetIsFull() throws Exception {
        Cabinet cabinet = new Cabinet();
        cabinet.setName("102");
        cabinet.setCapacity(1);
        cabinet = cabinetRepository.save(cabinet);

        Device device1 = Device.builder()
                .name("Первый")
                .inventoryNumber("1000")
                .cabinet(cabinet)
                .status(DeviceStatus.IN_USE)
                .build();
        deviceRepository.save(device1);

        DeviceRequest request = new DeviceRequest();
        request.setName("Второй");
        request.setStatus(DeviceStatus.IN_USE);
        request.setCabinetId(cabinet.getId());

        // Ловим исключение, которое выбрасывает MockMvc
        Exception exception = assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/api/devices")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));
        });

        // Проверяем, что это именно та ошибка, которую мы ждем
        assertTrue(exception.getCause() instanceof RuntimeException);
        assertEquals("В кабинете нет свободных мест! Вместимость: 1", exception.getCause().getMessage());
    }
}