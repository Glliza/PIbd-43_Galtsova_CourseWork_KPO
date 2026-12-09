package com.example.backend;

import com.example.backend.dto.DeviceRequest;
import com.example.backend.entity.Cabinet;
import com.example.backend.entity.Device;
import com.example.backend.entity.DeviceStatus;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.repository.DeviceRepository;
import com.example.backend.service.DeviceService;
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
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private CabinetRepository cabinetRepository;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    void testCreateDevice_ThrowsException_WhenCabinetIsFull() {
        DeviceRequest request = new DeviceRequest();
        request.setName("Тестовая техника");
        request.setCabinetId(1L);

        Cabinet cabinet = new Cabinet();
        cabinet.setId(1L);
        cabinet.setCapacity(1); // Вместимость 1

        // Настраиваем репозиторий кабинетов
        when(cabinetRepository.findById(1L)).thenReturn(Optional.of(cabinet));
        // Настраиваем репозиторий устройств (уже 1 устройство в кабинете)
        when(deviceRepository.findByCabinetId(1L)).thenReturn(Collections.singletonList(new Device()));

        // Проверяем, что при создании вылетит ошибка
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.createDevice(request);
        });

        assertTrue(exception.getMessage().contains("В кабинете нет свободных мест"));
        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void testDeleteDevice_ThrowsException_WhenHasChildren() {
        Long id = 1L;
        Device device = new Device();
        device.setId(id);
        // У устройства есть ребенок
        device.setChildren(Collections.singletonList(new Device()));

        when(deviceRepository.findById(id)).thenReturn(Optional.of(device));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.deleteDevice(id);
        });

        assertEquals("Нельзя удалить устройство, пока к нему привязаны другие устройства.", exception.getMessage());
        verify(deviceRepository, never()).delete(any(Device.class));
    }
}