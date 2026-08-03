package com.example.pharmacyredis.dto;

public record SaleResult(
        boolean success,
        String employee,
        String message,
        Integer remainingStock
) {
}
