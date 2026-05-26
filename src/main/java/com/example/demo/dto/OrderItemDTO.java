package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OrderItemDTO {
    @NotNull(message = "Товар должен быть выбран")
    private Long productId;
    private String productName;

    @NotNull(message = "Укажите количество")
    @Min(value = 1, message = "Количество должно быть не менее 1")
    private Integer quantity;
}
