package com.example.backend.dto;

import com.example.backend.entity.DeviceStatus;
import lombok.Data;
import java.util.List;

@Data
public class DeviceResponse {
    private Long id;
    private String name;
    private String inventoryNumber;
    private DeviceStatus status;
    private Long cabinetId;
    private String cabinetName;
    private Long parentId;
    private String parentName;
    private List<DeviceResponse> children;
}