package com.HabitPact.controller;

import com.HabitPact.dto.CreatePactRequest;
import com.HabitPact.dto.PactResponse;
import com.HabitPact.service.PactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** The user id always comes from the token, never from the request, so nobody can act as someone else. */
@RestController
@RequestMapping("/pacts")
public class PactController {

    private final PactService pactService;

    public PactController(PactService pactService) {
        this.pactService = pactService;
    }

    @GetMapping
    public List<PactResponse> getMyPacts(@AuthenticationPrincipal Long userId) {
        return pactService.getMyPacts(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PactResponse createPact(@AuthenticationPrincipal Long userId, @Valid @RequestBody CreatePactRequest request) {
        return pactService.createPact(userId, request);
    }

    @PostMapping("/{id}/checkin")
    public PactResponse checkIn(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return pactService.checkIn(id, userId);
    }
}
