package com.epam.gymcrm.infrastructure.jpa.mapper;

import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TrainerMapper {

    public Trainer toDomain(TrainerEntity entity) {
        if (entity == null) {
            return null;
        }

        return Trainer.builder()
                .trainerId(entity.getId())
                .userId(entity.getUser().getId())
                .firstName(entity.getUser().getFirstName())
                .lastName(entity.getUser().getLastName())
                .username(entity.getUser().getUsername())
                .password(entity.getUser().getPassword())
                .isActive(entity.getUser().getIsActive())
                .specialization(entity.getSpecialization())
                .build();
    }

    public TrainerEntity toEntity(Trainer trainer) {
        if (trainer == null) {
            return null;
        }

        UserEntity user = UserEntity.builder()
                .firstName(trainer.getFirstName())
                .lastName(trainer.getLastName())
                .username(trainer.getUsername())
                .password(trainer.getPassword())
                .isActive(trainer.isActive())
                .build();

        return TrainerEntity.builder()
                .id(trainer.getTrainerId())
                .user(user)
                .specialization(trainer.getSpecialization())
                .build();
    }
}