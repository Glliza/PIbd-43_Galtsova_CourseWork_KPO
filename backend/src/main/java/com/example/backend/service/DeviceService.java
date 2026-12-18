package com.example.backend.service;

import com.example.backend.dto.DeviceRequest;
import com.example.backend.dto.DeviceResponse;
import com.example.backend.entity.Cabinet;
import com.example.backend.entity.Device;
import com.example.backend.entity.DeviceStatus;
import com.example.backend.repository.CabinetRepository;
import com.example.backend.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final CabinetRepository cabinetRepository;

    public List<DeviceResponse> getAllDevices() {
        // Берем только корневые и строим дерево
        return deviceRepository.findAll().stream()
                .filter(device -> device.getParent() == null)
                .sorted((d1, d2) -> d1.getInventoryNumber().compareTo(d2.getInventoryNumber()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<DeviceResponse> getDevicesByStatus(DeviceStatus status) {
        return deviceRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public DeviceResponse createDevice(DeviceRequest request) {
        Device device = new Device();
        device.setName(request.getName());
        device.setStatus(request.getStatus());

        // Генерация инвентарного номера
        Integer maxNumber = deviceRepository.findMaxInventoryNumber();
        int nextNumber = (maxNumber != null) ? maxNumber + 1 : 1000;
        device.setInventoryNumber(String.valueOf(nextNumber));

        // Привязка кабинета
        if (request.getCabinetId() != null) {
            Cabinet cabinet = cabinetRepository.findById(request.getCabinetId())
                    .orElseThrow(() -> new RuntimeException("Кабинет не найден"));
            device.setCabinet(cabinet);
        }

        // Привязка родителя
        if (request.getParentId() != null) {
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родительское устройство не найдено"));
            device.setParent(parent);
        }

        // Проверка: нельзя привязать к устройству, которое само является дочерним
        if (request.getParentId() != null) {
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родитель не найден"));

            // Если у родителя уже есть родитель — он дочерний, запрещаем
            if (parent.getParent() != null) {
                throw new RuntimeException("Нельзя добавить дочерний элемент к устройству, которое уже является дочерним!");
            }
            device.setParent(parent);
        } else {
            device.setParent(null);
        }

        // Проверка: родитель должен быть в том же кабинете
        if (request.getParentId() != null && request.getCabinetId() != null) {
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родительское устройство не найдено"));

            if (!parent.getCabinet().getId().equals(request.getCabinetId())) {
                throw new RuntimeException("Родитель и дочернее устройство должны быть в одном кабинете!");
            }
            device.setParent(parent);
        } else {
            device.setParent(null);
        }

        // Проверка вместимости кабинета
        if (request.getCabinetId() != null) {
            Cabinet cabinet = cabinetRepository.findById(request.getCabinetId())
                    .orElseThrow(() -> new RuntimeException("Кабинет не найден"));

            // Считаем, сколько техники уже в этом кабинете (только корневой, или всей?)
            // Лучше считать всю технику
            long deviceCount = deviceRepository.findByCabinetId(request.getCabinetId()).size();

            if (deviceCount >= cabinet.getCapacity()) {
                throw new RuntimeException("В кабинете нет свободных мест! Вместимость: " + cabinet.getCapacity());
            }
        }

        Device savedDevice = deviceRepository.save(device);
        return mapToResponse(savedDevice);
    }

    public DeviceResponse updateDevice(Long id, DeviceRequest request) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Устройство не найдено"));

        device.setName(request.getName());
        device.setStatus(request.getStatus());

        // Обновление кабинета
        if (request.getCabinetId() != null) {
            Cabinet cabinet = cabinetRepository.findById(request.getCabinetId())
                    .orElseThrow(() -> new RuntimeException("Кабинет не найден"));
            device.setCabinet(cabinet);
        } else {
            device.setCabinet(null);
        }

        // Обновление родителя (с защитой от цикла)
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new RuntimeException("Устройство не может быть родителем самого себя");
            }
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родительское устройство не найдено"));
            device.setParent(parent);
        } else {
            device.setParent(null);
        }

        // Проверка: родитель должен быть в том же кабинете
        if (request.getParentId() != null && request.getCabinetId() != null) {
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родительское устройство не найдено"));

            if (!parent.getCabinet().getId().equals(request.getCabinetId())) {
                throw new RuntimeException("Родитель и дочернее устройство должны быть в одном кабинете!");
            }
            device.setParent(parent);
        } else {
            device.setParent(null);
        }

        // Проверка: нельзя привязать к устройству, которое само является дочерним
        if (request.getParentId() != null) {
            Device parent = deviceRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Родитель не найден"));

            // Если у родителя уже есть родитель — он дочерний, запрещаем
            if (parent.getParent() != null) {
                throw new RuntimeException("Нельзя добавить дочерний элемент к устройству, которое уже является дочерним!");
            }
            device.setParent(parent);
        } else {
            device.setParent(null);
        }

        // В updateDevice проверяем вместимость только если меняется кабинет
        if (request.getCabinetId() != null && !request.getCabinetId().equals(device.getCabinet().getId())) {
            Cabinet newCabinet = cabinetRepository.findById(request.getCabinetId())
                    .orElseThrow(() -> new RuntimeException("Кабинет не найден"));

            long deviceCount = deviceRepository.findByCabinetId(request.getCabinetId()).size();

            if (deviceCount >= newCabinet.getCapacity()) {
                throw new RuntimeException("В кабинете нет свободных мест! Вместимость: " + newCabinet.getCapacity());
            }
        }

        Device updatedDevice = deviceRepository.save(device);
        return mapToResponse(updatedDevice);
    }

    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Устройство не найдено"));

        // Проверяем только реальных детей через запрос к репозиторию
        List<Device> children = deviceRepository.findAll().stream()
                .filter(d -> d.getParent() != null && d.getParent().getId().equals(id))
                .toList();

        if (!children.isEmpty()) {
            throw new RuntimeException("Нельзя удалить устройство, пока к нему привязаны другие устройства. Сначала отвяжите их.");
        }

        deviceRepository.delete(device);
    }

    // Новый метод: Возвращает абсолютно все устройства (для выбора родителя)
    public List<DeviceResponse> getAllForParentSelect() {
        return deviceRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DeviceResponse mapToResponse(Device device) {
        DeviceResponse response = new DeviceResponse();
        response.setId(device.getId());
        response.setName(device.getName());
        response.setInventoryNumber(device.getInventoryNumber());
        response.setStatus(device.getStatus());

        if (device.getCabinet() != null) {
            response.setCabinetId(device.getCabinet().getId());
            response.setCabinetName(device.getCabinet().getName());
        }
        if (device.getParent() != null) {
            response.setParentId(device.getParent().getId());
            response.setParentName(device.getParent().getName());
        }

        // Рекурсивно добавляем детей
        if (device.getChildren() != null && !device.getChildren().isEmpty()) {
            response.setChildren(device.getChildren().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }
}