package com.example.pharmacyredis.dto;

import java.time.Instant;

public record PharmacyAlert(
        String type,
        String message,
        Instant createdAt
) {
}
