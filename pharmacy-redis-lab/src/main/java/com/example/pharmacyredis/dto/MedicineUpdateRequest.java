package com.example.pharmacyredis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MedicineUpdateRequest(
        @NotBlank(message = "Tên thuốc không được để trống") String name,
        @NotNull(message = "Giá thuốc không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá thuốc phải lớn hơn 0") BigDecimal price,
        @NotNull(message = "Tồn kho không được để trống")
        @Min(value = 0, message = "Tồn kho không được âm") Integer stock
) {
}
