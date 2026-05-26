package com.example.demo.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @Size(min = 20, max = 60, message = "Name must be between 20 and 60 characters")
    @NotBlank
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank
    private String email;

    @Size(max = 400)
    private String address;

    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,16}$",
        message = "Password must be 8-16 chars with at least one uppercase and one special character"
    )
    private String password;
}