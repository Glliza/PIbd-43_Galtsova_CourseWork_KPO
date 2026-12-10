package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "inventory_id")
    @JsonIgnoreProperties({"items", "hibernateLazyInitializer", "handler"})
    private Inventory inventory;

    @ManyToOne
    @JoinColumn(name = "device_id")
    @JsonIgnoreProperties({"inventory", "children", "parent", "cabinet", "hibernateLazyInitializer", "handler"})
    private Device device;

    private boolean isChecked; // true - присутствует, false - отсутствует
}