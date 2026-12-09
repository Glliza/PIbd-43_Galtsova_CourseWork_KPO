package com.example.backend;

import com.example.backend.entity.Device;
import com.example.backend.entity.Inventory;
import com.example.backend.entity.InventoryStatus;
import com.example.backend.repository.DeviceRepository;
import com.example.backend.repository.InventoryItemRepository;
import com.example.backend.repository.InventoryRepository;
import com.example.backend.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void testStartInventory_ThrowsException_WhenActiveInventoryExists() {
        // Говорим репозиторию, что уже есть активная инвентаризация
        when(inventoryRepository.findByStatus(InventoryStatus.ACTIVE))
                .thenReturn(Optional.of(new Inventory()));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            inventoryService.startInventory();
        });

        assertEquals("Уже есть активная инвентаризация!", exception.getMessage());
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }
}