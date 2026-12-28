package com.HabitPact.dto;

public record AuthResponse(String token, Long userId, String username) {
}
