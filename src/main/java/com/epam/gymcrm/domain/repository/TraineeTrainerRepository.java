package com.epam.gymcrm.domain.repository;

import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;

import java.util.List;

public interface TraineeTrainerRepository {
    List<TrainerEntity> findTrainersNotAssignedToTrainee(String traineeUsername);
}
