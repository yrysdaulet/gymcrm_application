package com.epam.gymcrm.domain.repository;

import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TraineeRepository {
    Trainee save(Trainee trainee);
    Optional<Trainee> findByUsername(String username);
    void deleteByUsername(String username);
    List<Trainer> findUnassignedTrainers(String traineeUsername);
    Optional<Trainee> findById(Long id);

    boolean existsById(Long Id);
}