package com.example.backend.service;

import com.example.backend.dto.InventoryResponse;
import com.example.backend.entity.*;
import com.example.backend.repository.DeviceRepository;
import com.example.backend.repository.InventoryItemRepository;
import com.example.backend.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final DeviceRepository deviceRepository;

    // 1. Начать инвентаризацию
    public InventoryResponse startInventory() {
        // Проверяем, нет ли уже активной
        if (inventoryRepository.findByStatus(InventoryStatus.ACTIVE).isPresent()) {
            throw new RuntimeException("Уже есть активная инвентаризация!");
        }

        Inventory inventory = new Inventory();
        inventory.setStartDate(LocalDateTime.now());
        inventory.setStatus(InventoryStatus.ACTIVE);
        inventory = inventoryRepository.save(inventory);

        // Берем всю технику и сортируем по инвентарному номеру (как числа)
        List<Device> devices = deviceRepository.findAll().stream()
                .sorted((d1, d2) -> Integer.compare(
                        Integer.parseInt(d1.getInventoryNumber()),
                        Integer.parseInt(d2.getInventoryNumber())
                ))
                .collect(Collectors.toList());

        List<InventoryItem> items = new ArrayList<>();
        for (Device device : devices) {
            InventoryItem item = new InventoryItem();
            item.setInventory(inventory);
            item.setDevice(device);
            item.setChecked(false);
            items.add(item);
        }
        inventoryItemRepository.saveAll(items);

        inventory.setItems(items);
        return mapToResponse(inventory);
    }

    // 2. Получить активную инвентаризацию
    public InventoryResponse getActiveInventory() {
        Inventory inventory = inventoryRepository.findByStatus(InventoryStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Нет активной инвентаризации"));
        return mapToResponse(inventory);
    }

    // 3. Отметить галочку (проверено/не проверено)
    public void toggleItem(Long itemId, boolean isChecked) {
        InventoryItem item = inventoryItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        if (item.getInventory().getStatus() != InventoryStatus.ACTIVE) {
            throw new RuntimeException("Нельзя менять завершенную инвентаризацию");
        }

        // Обновляем текущий элемент
        item.setChecked(isChecked);
        inventoryItemRepository.save(item);

        // Если это родитель, обновляем всех его детей
        if (item.getDevice().getChildren() != null) {
            for (Device child : item.getDevice().getChildren()) {
                // Находим запись инвентаризации для ребенка и обновляем
                InventoryItem childItem = inventoryItemRepository.findAll().stream()
                        .filter(i -> i.getDevice().getId().equals(child.getId()) && i.getInventory().getId().equals(item.getInventory().getId()))
                        .findFirst().orElse(null);

                if (childItem != null) {
                    childItem.setChecked(isChecked);
                    inventoryItemRepository.save(childItem);
                }
            }
        }
    }

    // 4. Завершить инвентаризацию
    public void completeInventory(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Инвентаризация не найдена"));

        if (inventory.getStatus() == InventoryStatus.COMPLETED) {
            throw new RuntimeException("Инвентаризация уже завершена");
        }

        inventory.setStatus(InventoryStatus.COMPLETED);
        inventory.setEndDate(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        InventoryResponse response = new InventoryResponse();
        response.setId(inventory.getId());
        response.setStartDate(inventory.getStartDate());
        response.setEndDate(inventory.getEndDate());
        response.setStatus(inventory.getStatus().name());

        // 1. Находим все корневые элементы и СОРТИРУЕМ их по номеру
        List<InventoryItem> rootItems = inventory.getItems().stream()
                .filter(item -> item.getDevice().getParent() == null)
                .sorted((i1, i2) -> Integer.compare(
                        Integer.parseInt(i1.getDevice().getInventoryNumber()),
                        Integer.parseInt(i2.getDevice().getInventoryNumber())
                ))
                .collect(Collectors.toList());

        // 2. Строим дерево
        response.setItems(rootItems.stream().map(this::mapItemToDto).collect(Collectors.toList()));
        return response;
    }

    private InventoryResponse.ItemDto mapItemToDto(InventoryItem item) {
        InventoryResponse.ItemDto dto = new InventoryResponse.ItemDto();
        dto.setItemId(item.getId());
        dto.setInventoryNumber(item.getDevice().getInventoryNumber());
        dto.setDeviceName(item.getDevice().getName());
        dto.setChecked(item.isChecked());

        if (item.getDevice().getChildren() != null && !item.getDevice().getChildren().isEmpty()) {
            List<InventoryResponse.ItemDto> childrenDtos = new ArrayList<>();

            // Сортируем детей по номеру
            List<Device> sortedChildren = item.getDevice().getChildren().stream()
                    .sorted((d1, d2) -> Integer.compare(
                            Integer.parseInt(d1.getInventoryNumber()),
                            Integer.parseInt(d2.getInventoryNumber())
                    ))
                    .collect(Collectors.toList());

            for (Device child : sortedChildren) {
                InventoryItem childItem = item.getInventory().getItems().stream()
                        .filter(i -> i.getDevice().getId().equals(child.getId()))
                        .findFirst().orElse(null);
                if (childItem != null) {
                    childrenDtos.add(mapItemToDto(childItem));
                }
            }
            dto.setChildren(childrenDtos);
        }
        return dto;
    }

    public List<InventoryResponse> getHistory() {
        return inventoryRepository.findAll().stream()
                .filter(inv -> inv.getStatus() == InventoryStatus.COMPLETED)
                // Сортируем историю по дате завершения (сначала новые)
                .sorted((i1, i2) -> i2.getEndDate().compareTo(i1.getEndDate()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public InventoryResponse getById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Инвентаризация не найдена"));
        return mapToResponse(inventory);
    }
}