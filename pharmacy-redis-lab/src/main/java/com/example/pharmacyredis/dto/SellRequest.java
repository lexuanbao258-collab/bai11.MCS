package com.example.pharmacyredis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SellRequest(
        @NotBlank(message = "Tên nhân viên không được để trống") String employee,
        @NotNull(message = "Số lượng bán không được để trống")
        @Min(value = 1, message = "Số lượng bán phải lớn hơn 0") Integer quantity
) {
}
