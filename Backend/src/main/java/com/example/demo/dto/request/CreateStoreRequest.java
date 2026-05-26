package com.example.demo.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateStoreRequest {
    @Size(min = 20, max = 60, message = "Name must be between 20 and 60 characters")
    @NotBlank
    private String name;

    @Email @NotBlank
    private String email;

    @Size(max = 400)
    private String address;

    @NotNull
    private Long ownerId;
}