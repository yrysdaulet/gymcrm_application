package com.epam.gymcrm.domain.repository;

import com.epam.gymcrm.domain.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository {
    Trainer save(Trainer trainer);
    Optional<Trainer> findByUsername(String username);
    List<Trainer> findAll();
    Optional<Trainer> findById(Long id);

    boolean existsById(Long Id);
}