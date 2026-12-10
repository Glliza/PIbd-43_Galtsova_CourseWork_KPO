package com.example.backend;

import com.example.backend.entity.Inventory;
import com.example.backend.entity.InventoryItem;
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

    @Test
    void testCompleteInventory_Success() {
        Long id = 1L;
        Inventory inventory = new Inventory();
        inventory.setId(id);
        inventory.setStatus(InventoryStatus.ACTIVE);

        when(inventoryRepository.findById(id)).thenReturn(Optional.of(inventory));

        inventoryService.completeInventory(id);

        assertEquals(InventoryStatus.COMPLETED, inventory.getStatus());
        assertNotNull(inventory.getEndDate()); // Дата завершения должна появиться
        verify(inventoryRepository, times(1)).save(inventory);
    }

    @Test
    void testToggleItem_ThrowsException_WhenInventoryCompleted() {
        Long itemId = 1L;
        InventoryItem item = new InventoryItem();
        item.setId(itemId);

        Inventory inventory = new Inventory();
        inventory.setStatus(InventoryStatus.COMPLETED); // Инвентаризация уже завершена
        item.setInventory(inventory);

        when(inventoryItemRepository.findById(itemId)).thenReturn(Optional.of(item));

        assertThrows(RuntimeException.class, () -> {
            inventoryService.toggleItem(itemId, true);
        });
    }
}