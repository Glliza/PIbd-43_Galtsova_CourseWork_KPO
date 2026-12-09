package com.example.backend.repository;

import com.example.backend.entity.Device;
import com.example.backend.entity.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    boolean existsByInventoryNumber(String inventoryNumber);
    List<Device> findByStatus(DeviceStatus status);
    List<Device> findByCabinetId(Long cabinetId);

    @Query("SELECT MAX(CAST(d.inventoryNumber AS int)) FROM Device d")
    Integer findMaxInventoryNumber();
}