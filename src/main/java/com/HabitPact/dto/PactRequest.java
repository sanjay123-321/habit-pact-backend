package com.HabitPact.dto;

import lombok.Data;

@Data
public class PactRequest {
    private Long senderId;
    private Long receiverId;
    private String habitName;
}
