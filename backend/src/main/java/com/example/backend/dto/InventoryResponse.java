package com.example.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InventoryResponse {
    private Long id;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private List<ItemDto> items;


    @Data
    public static class ItemDto {
        private Long itemId;
        private String inventoryNumber;
        private String deviceName;
        private boolean isChecked;
        private List<ItemDto> children;
    }
}