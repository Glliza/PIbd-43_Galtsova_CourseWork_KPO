package com.example.backend.controller;

import com.example.backend.dto.InventoryResponse;
import com.example.backend.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/start")
    public ResponseEntity<InventoryResponse> start() {
        return ResponseEntity.ok(inventoryService.startInventory());
    }

    @GetMapping("/active")
    public ResponseEntity<InventoryResponse> getActive() {
        return ResponseEntity.ok(inventoryService.getActiveInventory());
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<Void> toggleItem(@PathVariable Long itemId, @RequestParam boolean isChecked) {
        inventoryService.toggleItem(itemId, isChecked);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable Long id) {
        inventoryService.completeInventory(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/history")
    public ResponseEntity<List<InventoryResponse>> getHistory() {
        return ResponseEntity.ok(inventoryService.getHistory());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getById(id));
    }

}