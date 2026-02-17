package com.epam.gymcrm.domain.repository;

import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;

import java.time.LocalDateTime;
import java.util.List;

public interface TrainingRepository {
    Training save(Training training);
    List<Training> findByTraineeUsernameAndCriteria(String traineeUsername,
                                                    LocalDateTime fromDate,
                                                    LocalDateTime toDate,
                                                    String trainerName,
                                                    TrainingType trainingType);
    List<Training> findByTrainerUsernameAndCriteria(String trainerUsername,
                                                    LocalDateTime fromDate,
                                                    LocalDateTime toDate,
                                                    String traineeName);
    void deleteByTraineeUsername(String traineeUsername);
    boolean existsById(Long id);
}