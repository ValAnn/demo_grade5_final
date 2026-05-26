package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;

    @NotBlank(message = "Имя обязательно")
    @Size(min = 2, max = 60, message = "Имя должно быть от 2 до 60 символов")
    private String username;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Введите корректный email")
    private String email;

    private String password;

    private String role;
}
