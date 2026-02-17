package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import com.epam.gymcrm.domain.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrainingServiceImpl implements TrainingService {

    private final TrainingRepository trainingRepo;
    private final TraineeRepository traineeRepo;
    private final TrainerRepository trainerRepo;

    @Override
    @Transactional
    public Training create(Training training,  String traineeUsername, String trainerUsername) {

        Trainee trainee= traineeRepo.findByUsername(traineeUsername)
                .orElseThrow(() -> new NotFoundException("Trainee not found"));


        Trainer trainer = trainerRepo.findByUsername(trainerUsername)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));

        log.info("Creating training '{}' for trainee {} trainer {}",
                training.getTrainingName(),
                traineeUsername,
                trainerUsername);
        training.setTraineeId(trainee.getTraineeId());
        training.setTrainerId(trainer.getTrainerId());
        return trainingRepo.save(training);
    }


}