package com.HabitPact.repository;

import com.HabitPact.entity.Pact;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PactRepository extends JpaRepository<Pact, Long> {

    /**
     * Loads the pacts and both users in one query. Without "join fetch", reading each partner's name
     * would run one more query per pact (the N+1 problem).
     */
    @Query("select p from Pact p join fetch p.sender s join fetch p.receiver r "
            + "where s.id = :userId or r.id = :userId order by p.id")
    List<Pact> findAllForUser(Long userId);

    /** Locks the row, so two partners checking in at the same moment can't overwrite each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pact p where p.id = :id")
    Optional<Pact> findByIdForUpdate(Long id);
}
