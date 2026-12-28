package com.HabitPact.service;

import com.HabitPact.dto.CreatePactRequest;
import com.HabitPact.dto.PactResponse;
import com.HabitPact.entity.Pact;
import com.HabitPact.entity.User;
import com.HabitPact.exception.ApiException;
import com.HabitPact.repository.PactRepository;
import com.HabitPact.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PactServiceTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 1);
    private static final long SANJAY = 1L;
    private static final long PRIYA = 2L;

    private final PactRepository pacts = mock(PactRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private Pact pact;

    @BeforeEach
    void setUp() {
        pact = new Pact();
        pact.setId(10L);
        pact.setHabitName("Read");
        pact.setSender(user(SANJAY, "sanjay"));
        pact.setReceiver(user(PRIYA, "priya"));
        pact.setStartDate(DAY_1);
        when(pacts.findByIdForUpdate(10L)).thenReturn(Optional.of(pact));
        when(pacts.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void streakGrowsOnlyWhenBothCheckIn() {
        assertEquals(0, checkIn(SANJAY, DAY_1).streakCount());
        assertEquals(1, checkIn(PRIYA, DAY_1).streakCount());
    }

    @Test
    void streakContinuesOnTheNextDay() {
        bothCheckIn(DAY_1);
        bothCheckIn(DAY_1.plusDays(1));
        assertEquals(2, pact.getStreakCount());
    }

    @Test
    void checkingInTwiceOnOneDayIsRejectedAndDoesNotAddToTheStreak() {
        bothCheckIn(DAY_1);
        assertEquals(HttpStatus.CONFLICT, statusOf(() -> checkIn(SANJAY, DAY_1)));
        assertEquals(1, pact.getStreakCount());
    }

    @Test
    void streakResetsForBothWhenOnePartnerMissesADay() {
        bothCheckIn(DAY_1);
        checkIn(SANJAY, DAY_1.plusDays(1)); // Priya misses day 2
        checkIn(SANJAY, DAY_1.plusDays(2));
        assertEquals(1, checkIn(PRIYA, DAY_1.plusDays(2)).streakCount());
    }

    @Test
    void brokenStreakShowsAsZeroBeforeAnyoneChecksInAgain() {
        bothCheckIn(DAY_1);
        assertEquals(1, PactService.currentStreak(pact, DAY_1.plusDays(1)));
        assertEquals(0, PactService.currentStreak(pact, DAY_1.plusDays(2)));
    }

    @Test
    void outsiderCannotCheckIn() {
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> checkIn(99L, DAY_1)));
    }

    @Test
    void eachPartnerSeesTheOthersNameAndStatus() {
        checkIn(SANJAY, DAY_1);
        when(pacts.findAllForUser(PRIYA)).thenReturn(java.util.List.of(pact));
        PactResponse seenByPriya = service(DAY_1).getMyPacts(PRIYA).get(0);
        assertEquals("sanjay", seenByPriya.partnerUsername());
        assertTrue(seenByPriya.partnerCheckedInToday());
        assertEquals(false, seenByPriya.checkedInToday());
    }

    @Test
    void cannotMakeAPactWithYourself() {
        when(users.findById(SANJAY)).thenReturn(Optional.of(pact.getSender()));
        when(users.findByUsername("sanjay")).thenReturn(Optional.of(pact.getSender()));
        assertEquals(HttpStatus.BAD_REQUEST,
                statusOf(() -> service(DAY_1).createPact(SANJAY, new CreatePactRequest("sanjay", "Read"))));
    }

    private void bothCheckIn(LocalDate day) {
        checkIn(SANJAY, day);
        checkIn(PRIYA, day);
    }

    private PactResponse checkIn(long userId, LocalDate day) {
        return service(day).checkIn(10L, userId);
    }

    private PactService service(LocalDate day) {
        Clock clock = Clock.fixed(day.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new PactService(pacts, users, clock);
    }

    private static HttpStatus statusOf(Runnable action) {
        return assertThrows(ApiException.class, action::run).getStatus();
    }

    private static User user(long id, String name) {
        User user = new User();
        user.setId(id);
        user.setUsername(name);
        return user;
    }
}
