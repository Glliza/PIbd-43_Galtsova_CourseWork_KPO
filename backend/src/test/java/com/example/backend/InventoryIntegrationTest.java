package com.example.backend;

import com.example.backend.entity.Cabinet;
import com.example.backend.entity.Device;
import com.example.backend.entity.DeviceStatus;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.repository.DeviceRepository;
import com.example.backend.repository.InventoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin", roles = {"ADMIN"})
class InventoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private CabinetRepository cabinetRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        inventoryRepository.deleteAll();
        deviceRepository.deleteAll();
        cabinetRepository.deleteAll();
    }

    @Test
    void testFullInventoryCycle() throws Exception {
        // 1. Подготовка: создаем кабинет и технику
        Cabinet cabinet = new Cabinet();
        cabinet.setName("101");
        cabinet.setCapacity(5);
        cabinet = cabinetRepository.save(cabinet);

        Device device = Device.builder()
                .name("Принтер")
                .inventoryNumber("1000")
                .cabinet(cabinet)
                .status(DeviceStatus.IN_USE)
                .build();
        deviceRepository.save(device);

        // 2. Начинаем инвентаризацию
        String startResponse = mockMvc.perform(post("/api/inventories/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.items.size()").value(1))
                .andReturn().getResponse().getContentAsString();

        // Извлекаем ID инвентаризации и ID записи (itemId) из ответа
        Long inventoryId = objectMapper.readTree(startResponse).get("id").asLong();
        Long itemId = objectMapper.readTree(startResponse).get("items").get(0).get("itemId").asLong();

        // 3. Отмечаем галочку (isChecked = true)
        mockMvc.perform(put("/api/inventories/items/" + itemId + "?isChecked=true"))
                .andExpect(status().isOk());

        // 4. Проверяем, что галочка сохранилась
        mockMvc.perform(get("/api/inventories/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].checked").value(true));

        // 5. Завершаем инвентаризацию
        mockMvc.perform(post("/api/inventories/" + inventoryId + "/complete"))
                .andExpect(status().isOk());

        // 6. Проверяем историю
        mockMvc.perform(get("/api/inventories/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));
    }
}