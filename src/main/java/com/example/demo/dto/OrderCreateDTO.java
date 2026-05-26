package com.example.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderCreateDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private Double totalSum;

    @NotEmpty(message = "Заказ не может быть пустым")
    @Valid
    private List<OrderItemDTO> items = new ArrayList<>();
}
