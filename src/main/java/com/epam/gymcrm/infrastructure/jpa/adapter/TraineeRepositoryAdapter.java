package com.epam.gymcrm.infrastructure.jpa.adapter;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.TraineeEntity;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;
import com.epam.gymcrm.infrastructure.jpa.mapper.TraineeMapper;
import com.epam.gymcrm.infrastructure.jpa.mapper.TrainerMapper;
import com.epam.gymcrm.infrastructure.jpa.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TraineeRepositoryAdapter implements TraineeRepository {

    private final JpaUserRepository userRepo;
    private final JpaTraineeRepository traineeRepo;
    private final JpaTrainerRepository trainerRepo;

    private final JpaTrainingRepository trainingRepo;
    private final JpaTraineeTrainerRepository traineeTrainerRepo;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;

    @Override
    public Trainee save(Trainee trainee) {
        UserEntity userEntity;
        TraineeEntity traineeEntity;
        if (trainee.getUserId() != null) {
            userEntity = userRepo.findById(trainee.getUserId())
                    .orElseThrow(() -> new NotFoundException("User not found"));
            traineeEntity = traineeRepo.findByUserUsername(trainee.getUsername())
                    .orElseThrow(() -> new NotFoundException("Trainee not found"));
            userEntity.setFirstName(trainee.getFirstName());
            userEntity.setLastName(trainee.getLastName());
            userEntity.setPassword(trainee.getPassword());
            userEntity.setIsActive(trainee.isActive());
            Set<TrainerEntity> trainerEntities = trainee.getTrainers() == null
                    ? new HashSet<>()
                    : trainee.getTrainers().stream()
                    .map(trainer -> trainerRepo.findByUserUsername(trainer.getUsername())
                            .orElseThrow(() -> new NotFoundException("Trainer not found " + trainer.getUsername())))
                    .collect(Collectors.toSet());

            traineeEntity.setTrainers(trainerEntities);
            traineeEntity.setDateOfBirth(trainee.getDateOfBirth());
            traineeEntity.setAddress(trainee.getAddress());
        } else {

            traineeEntity = traineeMapper.toEntity(trainee);
            userEntity = traineeEntity.getUser();

        }

        userRepo.save(userEntity);
        traineeEntity = traineeRepo.save(traineeEntity);

        return traineeMapper.toDomain(traineeEntity);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return traineeRepo.findByUserUsername(username).map(traineeMapper::toDomain);
    }

    @Override
    public void deleteByUsername(String username) {
        trainingRepo.deleteByTraineeUserUsername(username);
        traineeRepo.findByUserUsername(username).ifPresent(traineeRepo::delete);
        userRepo.findByUsername(username).ifPresent(userRepo::delete);
    }
    @Override
    public List<Trainer> findUnassignedTrainers(String traineeUsername) {
        return traineeTrainerRepo.findTrainersNotAssignedToTrainee(traineeUsername)
                .stream()
                .map(trainerMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        return traineeRepo.findById(id).map(traineeMapper::toDomain);
    }

    @Override
    public boolean existsById(Long id) {
        return traineeRepo.existsById(id);
    }
}