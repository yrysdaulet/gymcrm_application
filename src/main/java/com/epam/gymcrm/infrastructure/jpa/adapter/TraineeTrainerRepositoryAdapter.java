package com.epam.gymcrm.infrastructure.jpa.adapter;
import com.epam.gymcrm.domain.repository.TraineeTrainerRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaTraineeTrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
@RequiredArgsConstructor
public class TraineeTrainerRepositoryAdapter implements TraineeTrainerRepository{
    private final JpaTraineeTrainerRepository jpaTrainerRepo;
    @Override
    public List<TrainerEntity> findTrainersNotAssignedToTrainee(String traineeUsername) {
        return jpaTrainerRepo.findTrainersNotAssignedToTrainee(traineeUsername);
    }
}
