package com.example.backend;

import com.example.backend.entity.Cabinet;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.service.CabinetService;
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
class CabinetServiceTest {

    @Mock
    private CabinetRepository cabinetRepository;

    @InjectMocks
    private CabinetService cabinetService;

    @Test
    void testCreateCabinet_Success() {
        // Дано: кабинет с названием "101"
        Cabinet cabinet = new Cabinet();
        cabinet.setName("101");

        // Мокаем поведение репозитория
        when(cabinetRepository.existsByName("101")).thenReturn(false);
        when(cabinetRepository.save(any(Cabinet.class))).thenReturn(cabinet);

        // Когда: вызываем метод создания
        Cabinet created = cabinetService.createCabinet(cabinet);

        // Тогда: проверяем результат
        assertNotNull(created);
        verify(cabinetRepository, times(1)).save(cabinet);
    }

    @Test
    void testCreateCabinet_ThrowsException_WhenNameExists() {
        Cabinet cabinet = new Cabinet();
        cabinet.setName("101");

        when(cabinetRepository.existsByName("101")).thenReturn(true);

        // Проверяем, что будет выброшено исключение
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cabinetService.createCabinet(cabinet);
        });

        assertEquals("Кабинет с таким названием уже существует", exception.getMessage());
        verify(cabinetRepository, never()).save(any(Cabinet.class));
    }

    @Test
    void testDeleteCabinet_Success() {
        Long id = 1L;
        when(cabinetRepository.existsById(id)).thenReturn(true);

        cabinetService.deleteCabinet(id);

        verify(cabinetRepository, times(1)).deleteById(id);
    }

    @Test
    void testUpdateCabinet_Success() {
        Long id = 1L;
        Cabinet existing = new Cabinet();
        existing.setId(id);
        existing.setName("101");

        Cabinet updatedDetails = new Cabinet();
        updatedDetails.setName("101-А");
        updatedDetails.setCapacity(20);

        when(cabinetRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cabinetRepository.existsByName("101-А")).thenReturn(false); // Новое имя свободно
        when(cabinetRepository.save(any(Cabinet.class))).thenReturn(existing);

        Cabinet result = cabinetService.updateCabinet(id, updatedDetails);
        assertEquals("101-А", result.getName());
        assertEquals(20, result.getCapacity());
    }

    @Test
    void testUpdateCabinet_ThrowsException_WhenNewNameExists() {
        Long id = 1L;
        Cabinet existing = new Cabinet();
        existing.setId(id);
        existing.setName("101");

        Cabinet updatedDetails = new Cabinet();
        updatedDetails.setName("102"); // Имя занято другим кабинетом

        when(cabinetRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cabinetRepository.existsByName("102")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> cabinetService.updateCabinet(id, updatedDetails));
    }

}