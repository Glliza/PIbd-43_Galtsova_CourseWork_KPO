package com.example.backend.repository;

import com.example.backend.entity.Inventory;
import com.example.backend.entity.InventoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByStatus(InventoryStatus status);
}