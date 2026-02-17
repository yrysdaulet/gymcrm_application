package com.epam.gymcrm.infrastructure.jpa.mapper;

import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainingEntity;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {

    public Training toDomain(TrainingEntity entity) {
        if (entity == null) {
            return null;
        }

        return Training.builder()
                .trainingId(entity.getId())
                .trainingName(entity.getTrainingName())
                .trainingType(entity.getTrainingType())
                .trainingDate(entity.getTrainingDate())
                .trainingDuration(entity.getTrainingDuration())
                .traineeId(entity.getTrainee() != null ?
                        entity.getTrainee().getId() : null)
                .trainerId(entity.getTrainer() != null ?
                        entity.getTrainer().getId() : null)
                .build();
    }

    public TrainingEntity toEntity(Training training) {
        if (training == null) {
            return null;
        }

        return TrainingEntity.builder()
                .id(training.getTrainingId())
                .trainingName(training.getTrainingName())
                .trainingDuration(training.getTrainingDuration())
                .trainingDate(training.getTrainingDate())
                .trainingType(training.getTrainingType())
                .build();
    }
}