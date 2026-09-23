package com.HabitPact.controller;

import com.HabitPact.dto.PactRequest;
import com.HabitPact.entity.Pact;
import com.HabitPact.service.PactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pacts")
public class PactController {
    @Autowired
    PactService pactService;


    @PostMapping
    public Pact postPact(@RequestBody PactRequest pactRequest){
        return pactService.createPact(pactRequest.getSenderId(),pactRequest.getReceiverId(),pactRequest.getHabitName());
    }

    @PostMapping("/{id}/checkin")
    public Pact checkInPact(@PathVariable Long id, @RequestParam Long userId){
        return pactService.checkIn(id,userId);
    }
}
