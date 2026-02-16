package com.epam.gymcrm.infrastructure.jpa.mapper;

import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.infrastructure.jpa.entity.TraineeEntity;
import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TraineeMapper {

    public Trainee toDomain(TraineeEntity entity) {
        if (entity == null) {
            return null;
        }

        return Trainee.builder()
                .traineeId(entity.getId())
                .userId(entity.getUser().getId())
                .firstName(entity.getUser().getFirstName())
                .lastName(entity.getUser().getLastName())
                .username(entity.getUser().getUsername())
                .password(entity.getUser().getPassword())
                .isActive(entity.getUser().getIsActive())
                .dateOfBirth(entity.getDateOfBirth())
                .address(entity.getAddress())
                .trainers(null)
                .build();
    }

    public TraineeEntity toEntity(Trainee trainee) {
        if (trainee == null) {
            return null;
        }

        UserEntity user = UserEntity.builder()
                .id(trainee.getUserId())
                .firstName(trainee.getFirstName())
                .lastName(trainee.getLastName())
                .username(trainee.getUsername())
                .password(trainee.getPassword())
                .isActive(trainee.isActive())
                .build();

        return TraineeEntity.builder()
                .id(trainee.getTraineeId())
                .user(user)
                .dateOfBirth(trainee.getDateOfBirth())
                .address(trainee.getAddress())
                .build();
    }
}