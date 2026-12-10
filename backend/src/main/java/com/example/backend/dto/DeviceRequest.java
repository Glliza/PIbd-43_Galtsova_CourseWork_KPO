package com.example.backend.dto;

import com.example.backend.entity.DeviceStatus;
import lombok.Data;

@Data
public class DeviceRequest {
    private String name;
    private DeviceStatus status;
    private Long cabinetId;
    private Long parentId;
}