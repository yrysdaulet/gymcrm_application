package com.epam.gymcrm.infrastructure.jpa.repository;

import com.epam.gymcrm.infrastructure.jpa.entity.TraineeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTraineeRepository extends JpaRepository<TraineeEntity, Long> {
    Optional<TraineeEntity> findByUserUsername(String username);
    boolean existsById(Long id);
}