package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.application.exception.AuthenticationException;
import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.application.service.AuthenticationService;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.application.util.UsernameGenerator;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.model.firstCreation.TraineeWithGeneratedPassword;
import com.epam.gymcrm.domain.repository.*;
import com.epam.gymcrm.domain.service.TraineeService;
import com.epam.gymcrm.infrastructure.jpa.mapper.TrainerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TraineeServiceImpl implements TraineeService {

    private final TraineeRepository traineeRepo;
    private final TrainerRepository trainerRepo;
    private final TrainingRepository trainingRepo;
    private final TraineeTrainerRepository traineeTrainerRepo;
    private final AuthenticationService authService;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;
    private final TrainerMapper trainerMapper;

    @Override
    @Transactional
    public TraineeWithGeneratedPassword create(Trainee trainee) {
        log.info("Creating trainee: {} {}", trainee.getFirstName(), trainee.getLastName());

        String username = usernameGenerator.generate(
                trainee.getFirstName(),
                trainee.getLastName());

        PasswordGenerator.GeneratedPassword generated = passwordGenerator.generate();

        trainee.setUsername(username);
        trainee.setPassword(generated.encoded());
        trainee.setActive(true);

        Trainee saved = traineeRepo.save(trainee);
        log.info("Trainee created with username: {} and password {}", saved.getUsername(), generated.raw());
        return new TraineeWithGeneratedPassword(saved, generated.raw());
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee findByUsername(String username, String rawPassword) {
        log.debug("Finding trainee by username: {}", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid trainee credentials");
        }
        return traineeRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainee not found"));
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldRawPassword, String newRawPassword) {
        log.info("Changing trainee password from {} to {}", oldRawPassword, newRawPassword);
        Trainee trainee = traineeRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainee not found"));
        if (!authService.authenticateTrainee(username, oldRawPassword)) {
            throw new AuthenticationException("Old password incorrect");
        }
        trainee.setPassword(passwordGenerator.encodePassword(newRawPassword));
        traineeRepo.save(trainee);
    }

    @Override
    @Transactional
    public Trainee update(Trainee trainee, String rawPassword) {
        log.info("Updating trainee to {} with pass {}", trainee, rawPassword);

        if (!authService.authenticateTrainee(trainee.getUsername(), rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        Trainee existing = traineeRepo.findByUsername(trainee.getUsername())
                .orElseThrow(() -> new NotFoundException("Trainee not found"));

        existing.setFirstName(trainee.getFirstName());
        existing.setLastName(trainee.getLastName());
        existing.setDateOfBirth(trainee.getDateOfBirth());
        existing.setAddress(trainee.getAddress());
        return traineeRepo.save(existing);
    }

    @Override
    @Transactional
    public void activate(String username, String rawPassword, boolean active) {
        log.info("{} trainee: {}", active ? "Activating" : "De-activating", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        Trainee trainee = traineeRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainee not found"));
        trainee.setActive(active);
        traineeRepo.save(trainee);
    }

    @Override
    @Transactional
    public void delete(String username, String rawPassword) {
        log.warn("Deleting trainee: {}", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        traineeRepo.deleteByUsername(username);
        log.info("Trainee deleted: {}", username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String rawPassword,
                                       LocalDateTime from, LocalDateTime to,
                                       String trainerName, TrainingType trainingType) {
        log.debug("Fetching trainings for trainee: {}", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        if (traineeRepo.findByUsername(username).isEmpty()) {
            throw new NotFoundException("Trainee not found");
        }
        return trainingRepo.findByTraineeUsernameAndCriteria(username, from, to, trainerName, trainingType);
        }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username, String rawPassword) {
        log.debug("Fetching unassigned trainers for trainee: {}", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        return traineeTrainerRepo.findTrainersNotAssignedToTrainee(username)
                .stream()
                .map(trainerMapper::toDomain)
                    .toList();
    }

    @Override
    @Transactional
    public void updateTrainers(String username, String rawPassword, List<String> trainerUsernames) {
        log.info("Updating trainer list for trainee: {}", username);
        if (!authService.authenticateTrainee(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        Trainee trainee = traineeRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainee not found"));
        List<Trainer> newTrainers = trainerUsernames.stream()
                .map(tu -> trainerRepo.findByUsername(tu)
                        .orElseThrow(() -> new NotFoundException("Trainer not found " + tu)))
                .toList();
        trainee.setTrainers(new HashSet<>(newTrainers));
        traineeRepo.save(trainee);

    }
}