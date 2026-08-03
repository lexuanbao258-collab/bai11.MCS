package com.example.pharmacyredis.config;

import com.example.pharmacyredis.entity.Medicine;
import com.example.pharmacyredis.repository.MedicineRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedMedicines(MedicineRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Medicine("Panadol Extra", new BigDecimal("25000"), 1),
                        new Medicine("Vitamin C 500mg", new BigDecimal("65000"), 50),
                        new Medicine("Berberin", new BigDecimal("18000"), 30)
                ));
            }
        };
    }
}
