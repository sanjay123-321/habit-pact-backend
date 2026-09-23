package com.HabitPact.repository;

import com.HabitPact.entity.Pact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PactRepository extends JpaRepository<Pact,Long> {
}
