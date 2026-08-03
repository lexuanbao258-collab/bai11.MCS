package com.example.pharmacyredis.exception;

public class MedicineNotFoundException extends RuntimeException {

    public MedicineNotFoundException(Long id) {
        super("Không tìm thấy thuốc có ID=" + id);
    }
}
