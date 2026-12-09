package com.example.backend.controller;

import com.example.backend.entity.Cabinet;
import com.example.backend.service.CabinetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cabinets")
@RequiredArgsConstructor
public class CabinetController {

    private final CabinetService cabinetService;

    @GetMapping
    public List<Cabinet> getAll() {
        return cabinetService.getAllCabinets();
    }

    @PostMapping
    public ResponseEntity<Cabinet> create(@RequestBody @io.swagger.v3.oas.annotations.media.Schema(example = "{\"name\": \"101/1\", \"description\": \"Кабинет техники\", \"capacity\": 20}") Cabinet cabinet) {
        return ResponseEntity.ok(cabinetService.createCabinet(cabinet));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cabinet> update(@PathVariable Long id, @RequestBody Cabinet cabinetDetails) {
        Cabinet updatedCabinet = cabinetService.updateCabinet(id, cabinetDetails);
        return ResponseEntity.ok(updatedCabinet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cabinetService.deleteCabinet(id);
        return ResponseEntity.ok().build();
    }
}