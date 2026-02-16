package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.application.exception.AuthenticationException;
import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.application.service.AuthenticationService;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.application.util.UsernameGenerator;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.firstCreation.TrainerWithGeneratedPassword;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import com.epam.gymcrm.domain.service.TrainerService;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepo;
    private final TraineeRepository traineeRepo;
    private final TrainingRepository trainingRepo;
    private final AuthenticationService authService;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;
    private final JpaUserRepository userRepo;

    @Override
    @Transactional
    public TrainerWithGeneratedPassword create(Trainer trainer) {
        log.info("Creating trainer: {} {}", trainer.getFirstName(), trainer.getLastName());

        String username = usernameGenerator.generate(
                trainer.getFirstName(),
                trainer.getLastName());

        PasswordGenerator.GeneratedPassword generated = passwordGenerator.generate();
        trainer.setUsername(username);
        trainer.setPassword(generated.encoded());
        trainer.setActive(true);

        Trainer saved = trainerRepo.save(trainer);
        log.info("Trainer created with username: {} and password {}", saved.getUsername(), generated.raw());

        return new TrainerWithGeneratedPassword(saved, generated.raw());
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer findByUsername(String username, String rawPassword) {
        log.debug("Finding trainer by username: {}", username);
        if (!authService.authenticateTrainer(username, rawPassword)) {
            throw new AuthenticationException("Invalid trainer credentials");
        }
        return trainerRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldRawPassword, String newRawPassword) {
        log.info("Changing trainer password from {} to {}", oldRawPassword, newRawPassword);
        Trainer trainer = trainerRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
        if (!authService.authenticateTrainer(username, oldRawPassword)) {
            throw new AuthenticationException("Old password incorrect");
        }
        trainer.setPassword(passwordGenerator.encodePassword(newRawPassword));
        trainerRepo.save(trainer);
    }

    @Override
    @Transactional
    public Trainer update(Trainer trainer, String rawPassword) {
        log.info("Updating trainer: {}", trainer.getUsername());
        if (!authService.authenticateTrainer(trainer.getUsername(), rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        Trainer existing = trainerRepo.findByUsername(trainer.getUsername())
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
        existing.setFirstName(trainer.getFirstName());
        existing.setLastName(trainer.getLastName());
        existing.setSpecialization(trainer.getSpecialization());
        return trainerRepo.save(existing);
    }

    @Override
    @Transactional
    public void activate(String username, String rawPassword, boolean active) {
        log.info("{} trainer: {}", active ? "Activating" : "De-activating", username);
        if (!authService.authenticateTrainer(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        Trainer trainer = trainerRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
        trainer.setActive(active);
        trainerRepo.save(trainer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String rawPassword,
                                       LocalDateTime from, LocalDateTime to,
                                       String traineeName) {
        log.debug("Fetching trainings for trainer: {}", username);
        if (!authService.authenticateTrainer(username, rawPassword)) {
            throw new AuthenticationException("Invalid credentials");
        }
        trainerRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
        return trainingRepo.findByTrainerUsernameAndCriteria(username, from, to, traineeName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> findAll() {
        log.debug("Fetching all trainers");
        return trainerRepo.findAll();
    }
}