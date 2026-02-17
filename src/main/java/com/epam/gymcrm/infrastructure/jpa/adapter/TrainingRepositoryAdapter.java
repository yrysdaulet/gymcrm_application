package com.epam.gymcrm.infrastructure.jpa.adapter;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainingEntity;
import com.epam.gymcrm.infrastructure.jpa.mapper.TrainingMapper;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaTraineeRepository;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaTrainerRepository;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaTrainingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TrainingRepositoryAdapter implements TrainingRepository {

    private final JpaTrainingRepository jpaRepo;
    private final JpaTraineeRepository jpaTraineeRepo;
    private final JpaTrainerRepository jpaTrainerRepo;
    private final TrainingMapper mapper ;

    @Override
    public Training save(Training training) {
        TrainingEntity entity = mapper.toEntity(training);
        entity.setTrainee(jpaTraineeRepo.findById(training.getTraineeId())
                .orElseThrow(()->new NotFoundException("Trainee not found")));
        entity.setTrainer(jpaTrainerRepo.findById(training.getTrainerId())
                .orElseThrow(()->new NotFoundException("Trainer not found")));
        TrainingEntity saved = jpaRepo.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<Training> findByTraineeUsernameAndCriteria(String traineeUsername,
                                                           LocalDateTime from,
                                                           LocalDateTime to,
                                                           String trainerName,
                                                           TrainingType trainingType) {
        return jpaRepo.findByTraineeUsernameAndCriteria(
                        traineeUsername, from, to, trainerName,
                        trainingType )
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Training> findByTrainerUsernameAndCriteria(String trainerUsername,
                                                           LocalDateTime from,
                                                           LocalDateTime to,
                                                           String traineeName) {
        return jpaRepo.findByTrainerUsernameAndCriteria(trainerUsername, from, to, traineeName)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByTraineeUsername(String traineeUsername) {
        jpaRepo.deleteByTraineeUserUsername(traineeUsername);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepo.existsById(id);
    }
}