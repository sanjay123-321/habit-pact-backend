package com.HabitPact.dto;

import java.time.LocalDate;

/** A pact as seen by the signed-in user. Matches PactDto in the Android app. */
public record PactResponse(
        Long id,
        String habitName,
        String partnerUsername,
        int streakCount,
        LocalDate startDate,
        boolean checkedInToday,
        boolean partnerCheckedInToday) {
}
