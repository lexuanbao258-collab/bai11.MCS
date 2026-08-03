package com.example.pharmacyredis.service;

import com.example.pharmacyredis.entity.Medicine;
import com.example.pharmacyredis.exception.MedicineNotFoundException;
import com.example.pharmacyredis.repository.MedicineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicineService {

    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineRepository repository;

    public MedicineService(MedicineRepository repository) {
        this.repository = repository;
    }

    public List<Medicine> getAllMedicines() {
        return repository.findAll();
    }

    @Cacheable(value = "medicines", key = "#id")
    @Transactional(readOnly = true)
    public Medicine getMedicineById(Long id) {
        log.info("CACHE MISS -> Đang truy vấn Database cho thuốc ID={}", id);
        return repository.findById(id)
                .orElseThrow(() -> new MedicineNotFoundException(id));
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    @Transactional
    public Medicine updateMedicine(Medicine medicine) {
        if (!repository.existsById(medicine.getId())) {
            throw new MedicineNotFoundException(medicine.getId());
        }
        log.info("Cập nhật thuốc ID={} và xóa cache medicines::{}", medicine.getId(), medicine.getId());
        return repository.save(medicine);
    }

    @CacheEvict(value = "medicines", key = "#id")
    @Transactional
    public Medicine resetStock(Long id, int stock) {
        Medicine medicine = repository.findById(id)
                .orElseThrow(() -> new MedicineNotFoundException(id));
        medicine.setStock(stock);
        return repository.save(medicine);
    }
}
