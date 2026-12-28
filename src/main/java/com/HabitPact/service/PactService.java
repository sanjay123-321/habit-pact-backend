package com.HabitPact.service;

import com.HabitPact.dto.CreatePactRequest;
import com.HabitPact.dto.PactResponse;
import com.HabitPact.entity.Pact;
import com.HabitPact.entity.User;
import com.HabitPact.exception.ApiException;
import com.HabitPact.repository.PactRepository;
import com.HabitPact.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class PactService {

    private final PactRepository pactRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public PactService(PactRepository pactRepository, UserRepository userRepository, Clock clock) {
        this.pactRepository = pactRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PactResponse> getMyPacts(Long userId) {
        return pactRepository.findAllForUser(userId).stream().map(p -> toResponse(p, userId)).toList();
    }

    @Transactional
    public PactResponse createPact(Long userId, CreatePactRequest request) {
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
        User receiver = userRepository.findByUsername(request.partnerUsername())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No user with that username."));
        if (receiver.getId().equals(userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't make a pact with yourself.");
        }
        Pact pact = new Pact();
        pact.setHabitName(request.habitName());
        pact.setSender(sender);
        pact.setReceiver(receiver);
        pact.setStartDate(today());
        return toResponse(pactRepository.save(pact), userId);
    }

    @Transactional
    public PactResponse checkIn(Long pactId, Long userId) {
        Pact pact = pactRepository.findByIdForUpdate(pactId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pact not found."));
        boolean isSender = pact.getSender().getId().equals(userId);
        if (!isSender && !pact.getReceiver().getId().equals(userId)) {
            // Same answer as a pact that doesn't exist, so outsiders learn nothing
            throw new ApiException(HttpStatus.NOT_FOUND, "Pact not found.");
        }

        LocalDate today = today();
        LocalDate myLast = isSender ? pact.getSenderLastCheckin() : pact.getReceiverLastCheckin();
        if (today.equals(myLast)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already checked in today.");
        }

        // Work out the streak before saving today's date, or a missed day would be hidden
        int streak = currentStreak(pact, today);
        if (isSender) {
            pact.setSenderLastCheckin(today);
        } else {
            pact.setReceiverLastCheckin(today);
        }
        if (today.equals(pact.getSenderLastCheckin()) && today.equals(pact.getReceiverLastCheckin())) {
            streak++;
        }
        pact.setStreakCount(streak);
        return toResponse(pactRepository.save(pact), userId);
    }

    /** The saved streak, or 0 if either partner's last check-in is older than yesterday. */
    static int currentStreak(Pact pact, LocalDate today) {
        LocalDate yesterday = today.minusDays(1);
        boolean broken = isBefore(pact.getSenderLastCheckin(), yesterday)
                || isBefore(pact.getReceiverLastCheckin(), yesterday);
        return broken ? 0 : pact.getStreakCount();
    }

    private static boolean isBefore(LocalDate lastCheckin, LocalDate yesterday) {
        return lastCheckin == null || lastCheckin.isBefore(yesterday);
    }

    private PactResponse toResponse(Pact pact, Long userId) {
        LocalDate today = today();
        boolean isSender = pact.getSender().getId().equals(userId);
        User partner = isSender ? pact.getReceiver() : pact.getSender();
        LocalDate mine = isSender ? pact.getSenderLastCheckin() : pact.getReceiverLastCheckin();
        LocalDate theirs = isSender ? pact.getReceiverLastCheckin() : pact.getSenderLastCheckin();
        return new PactResponse(pact.getId(), pact.getHabitName(), partner.getUsername(),
                currentStreak(pact, today), pact.getStartDate(), today.equals(mine), today.equals(theirs));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
