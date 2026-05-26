package com.example.demo.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RatingRequest {
    @NotNull
    private Long storeId;

    @Min(1) @Max(5)
    @NotNull
    private Integer rating;
}