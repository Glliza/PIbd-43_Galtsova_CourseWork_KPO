package com.example.backend.service;

import com.example.backend.entity.Cabinet;
import com.example.backend.repository.CabinetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CabinetService {

    private final CabinetRepository cabinetRepository;

    public List<Cabinet> getAllCabinets() {
        return cabinetRepository.findAll();
    }

    public Cabinet createCabinet(Cabinet cabinet) {
        if (cabinetRepository.existsByName(cabinet.getName())) {
            throw new RuntimeException("Кабинет с таким названием уже существует");
        }
        return cabinetRepository.save(cabinet);
    }

    public Cabinet updateCabinet(Long id, Cabinet cabinetDetails) {
        Cabinet cabinet = cabinetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Кабинет не найден"));

        if (!cabinet.getName().equals(cabinetDetails.getName()) &&
                cabinetRepository.existsByName(cabinetDetails.getName())) {
            throw new RuntimeException("Кабинет с таким названием уже существует");
        }

        cabinet.setName(cabinetDetails.getName());
        cabinet.setDescription(cabinetDetails.getDescription());
        cabinet.setCapacity(cabinetDetails.getCapacity());

        return cabinetRepository.save(cabinet);
    }

    public void deleteCabinet(Long id) {
        if (!cabinetRepository.existsById(id)) {
            throw new RuntimeException("Кабинет не найден");
        }
        cabinetRepository.deleteById(id);
    }
}