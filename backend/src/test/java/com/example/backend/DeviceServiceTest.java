package com.example.backend;

import com.example.backend.dto.DeviceRequest;
import com.example.backend.entity.Cabinet;
import com.example.backend.entity.Device;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.repository.DeviceRepository;
import com.example.backend.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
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
        cabinet.setCapacity(1);

        when(cabinetRepository.findById(1L)).thenReturn(Optional.of(cabinet));
        when(deviceRepository.findByCabinetId(1L)).thenReturn(Collections.singletonList(new Device()));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.createDevice(request);
        });

        assertTrue(exception.getMessage().contains("В кабинете нет свободных мест"));
        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void testDeleteDevice_ThrowsException_WhenHasChildren() {
        Long id = 1L;
        Device parent = new Device();
        parent.setId(id);

        Device child = new Device();
        child.setId(2L);
        child.setParent(parent); // У ребенка есть родитель

        when(deviceRepository.findById(id)).thenReturn(Optional.of(parent));
        // Возвращаем список, в котором есть ребенок (он ссылается на parent)
        when(deviceRepository.findAll()).thenReturn(List.of(parent, child));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.deleteDevice(id);
        });

        assertEquals("Нельзя удалить устройство, пока к нему привязаны другие устройства. Сначала отвяжите их.", exception.getMessage());
        verify(deviceRepository, never()).delete(any(Device.class));
    }

    @Test
    void testUpdateDevice_ThrowsException_WhenSettingSelfAsParent() {
        Long id = 1L;
        Device existing = new Device();
        existing.setId(id);

        DeviceRequest request = new DeviceRequest();
        request.setParentId(id);

        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.updateDevice(id, request);
        });

        assertEquals("Устройство не может быть родителем самого себя", exception.getMessage());
    }

    @Test
    void testUpdateDevice_ThrowsException_WhenParentInDifferentCabinet() {
        Long id = 1L;
        Device existing = new Device();
        existing.setId(id);

        Cabinet newCabinet = new Cabinet();
        newCabinet.setId(2L);

        Device parent = new Device();
        parent.setId(3L);
        Cabinet parentCabinet = new Cabinet();
        parentCabinet.setId(3L);
        parent.setCabinet(parentCabinet);

        DeviceRequest request = new DeviceRequest();
        request.setCabinetId(2L);
        request.setParentId(3L);

        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cabinetRepository.findById(2L)).thenReturn(Optional.of(newCabinet));
        when(deviceRepository.findById(3L)).thenReturn(Optional.of(parent));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            deviceService.updateDevice(id, request);
        });

        assertTrue(exception.getMessage().contains("должны быть в одном кабинете"));
    }

    @Test
    void testDeleteDevice_Success() {
        Long id = 1L;
        Device device = new Device();
        device.setId(id);
        device.setChildren(Collections.emptyList());

        when(deviceRepository.findById(id)).thenReturn(Optional.of(device));

        deviceService.deleteDevice(id);

        verify(deviceRepository, times(1)).delete(device);
    }
}