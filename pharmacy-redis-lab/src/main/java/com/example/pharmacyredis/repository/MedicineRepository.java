package com.example.pharmacyredis.repository;

import com.example.pharmacyredis.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
}
