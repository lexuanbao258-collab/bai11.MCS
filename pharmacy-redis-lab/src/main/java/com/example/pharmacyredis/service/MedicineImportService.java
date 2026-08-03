package com.example.pharmacyredis.service;

import com.example.pharmacyredis.dto.PharmacyAlert;
import com.example.pharmacyredis.entity.Medicine;
import com.example.pharmacyredis.exception.MedicineNotFoundException;
import com.example.pharmacyredis.repository.MedicineRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class MedicineImportService {

    private final MedicineRepository repository;
    private final PharmacyAlertPublisher publisher;

    public MedicineImportService(MedicineRepository repository, PharmacyAlertPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @CacheEvict(value = "medicines", key = "#id")
    @Transactional
    public Medicine importMedicine(Long id, int quantity) {
        Medicine medicine = repository.findById(id)
                .orElseThrow(() -> new MedicineNotFoundException(id));

        medicine.setStock(medicine.getStock() + quantity);
        Medicine saved = repository.save(medicine);

        publisher.publish(new PharmacyAlert(
                "IMPORT",
                "Đã nhập " + quantity + " hộp " + saved.getName(),
                Instant.now()
        ));

        return saved;
    }
}
