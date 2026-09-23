package com.HabitPact.service;

import com.HabitPact.entity.Pact;
import com.HabitPact.entity.User;
import com.HabitPact.repository.PactRepository;
import com.HabitPact.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

@Service
public class PactService {

    @Autowired
    PactRepository pactRepository;
    @Autowired
    UserRepository userRepository;

    public Pact createPact(Long senderId, Long receiverId, String habitName){
        Optional<User> senderUser = userRepository.findById(senderId);
        User sender = senderUser.orElseThrow();
        Optional<User> receiverUser = userRepository.findById(receiverId);
        User receiver = receiverUser.orElseThrow();

        Pact newPact = new Pact();
        newPact.setHabitName(habitName);
        newPact.setReceiver(receiver);
        newPact.setSender(sender);
        LocalDate startDate = LocalDate.now();
        newPact.setStartDate(startDate);
        return pactRepository.save(newPact);
    }

    public Pact checkIn(Long pactId, Long userId){
        Optional<Pact> pact = pactRepository.findById(pactId);
        Pact targetPact = pact.orElseThrow();
        int streakCount = targetPact.getStreakCount();

        streakCount = checkResetStreak(targetPact,streakCount);


        if(targetPact.getSender().getId().equals(userId)){
            targetPact.setSenderLastCheckin(LocalDate.now());
        }else{
            targetPact.setReceiverLastCheckin(LocalDate.now());
        }



        if(Objects.equals(targetPact.getSenderLastCheckin(),LocalDate.now()) && Objects.equals(targetPact.getReceiverLastCheckin(),LocalDate.now()))
            ++streakCount;

        targetPact.setStreakCount(streakCount);
        return pactRepository.save(targetPact);
    }

    public int checkResetStreak(Pact targetPact,int streakCount){
        if(targetPact.getSenderLastCheckin() != null && targetPact.getReceiverLastCheckin() != null){
            if(ChronoUnit.DAYS.between(targetPact.getReceiverLastCheckin(),LocalDate.now()) > 1 || ChronoUnit.DAYS.between(targetPact.getSenderLastCheckin(),LocalDate.now()) > 1)
                streakCount = 0;
        }

        return streakCount;
    }
}
