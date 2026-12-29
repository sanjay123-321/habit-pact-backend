package com.HabitPact.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePactRequest(
        @NotBlank String partnerUsername,
        @NotBlank @Size(max = 60) String habitName) {
}
