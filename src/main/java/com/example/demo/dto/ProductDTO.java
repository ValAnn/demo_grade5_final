package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProductDTO {
    private Long id;

    @NotBlank(message = "Название товара не должно быть пустым")
    @Size(min = 2, max = 100, message = "Название должно быть от 2 до 100 символов")
    private String name;

    @NotNull(message = "Цена должна быть указана")
    @Positive(message = "Цена должна быть больше нуля")
    private Double price;

    @Min(value = 0, message = "Скидка не может быть отрицательной")
    @Max(value = 100, message = "Скидка в процентах не может превышать 100%")
    private Double discountPercent;

    @Min(value = 0, message = "Скидка не может быть отрицательной")
    private Double discountFlat;
}
