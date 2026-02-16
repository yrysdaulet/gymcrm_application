package com.epam.gymcrm.infrastructure.jpa.repository;

import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTrainerRepository extends JpaRepository<TrainerEntity, Long> {
    Optional<TrainerEntity> findByUserUsername(String username);
    Optional<TrainerEntity> findById(Long id);
}