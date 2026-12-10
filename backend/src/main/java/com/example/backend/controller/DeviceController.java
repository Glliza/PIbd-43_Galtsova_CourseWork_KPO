package com.example.backend.controller;

import com.example.backend.dto.DeviceRequest;
import com.example.backend.dto.DeviceResponse;
import com.example.backend.entity.DeviceStatus;
import com.example.backend.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    public List<DeviceResponse> getAll(@RequestParam(required = false) DeviceStatus status) {
        if (status != null) {
            return deviceService.getDevicesByStatus(status);
        }
        return deviceService.getAllDevices();
    }

    @PostMapping
    public ResponseEntity<DeviceResponse> create(@RequestBody DeviceRequest request) {
        return ResponseEntity.ok(deviceService.createDevice(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeviceResponse> update(@PathVariable Long id, @RequestBody DeviceRequest request) {
        return ResponseEntity.ok(deviceService.updateDevice(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/all")
    public List<DeviceResponse> getAllForParentSelect() {
        return deviceService.getAllForParentSelect();
    }
}