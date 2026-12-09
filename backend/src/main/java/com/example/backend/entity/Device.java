package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "devices")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String inventoryNumber;

    @Enumerated(EnumType.STRING)
    private DeviceStatus status;

    // Связь с кабинетом
    @ManyToOne
    @JoinColumn(name = "cabinet_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @Schema(example = "1")
    private Cabinet cabinet;

    // Связь с родительским устройством
    @ManyToOne
    @JoinColumn(name = "parent_id")
    @JsonIgnoreProperties({"parent", "children", "cabinet", "hibernateLazyInitializer", "handler"})
    @Schema(example = "null")
    private Device parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @JsonIgnoreProperties({"parent", "cabinet"})
    @Schema(hidden = true)
    private List<Device> children;
}