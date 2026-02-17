package com.epam.gymcrm.application.service;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final TraineeRepository traineeRepo;
    private final TrainerRepository trainerRepo;
    private final PasswordGenerator passwordGenerator;

    public boolean authenticateTrainee(String username, String rawPassword) {
        return traineeRepo.findByUsername(username)
                .map(t -> passwordGenerator.matches(rawPassword, t.getPassword()))
                .orElseThrow(()->new NotFoundException("Trainee not found"));
    }

    public boolean authenticateTrainer(String username, String rawPassword) {
        return trainerRepo.findByUsername(username)
                .map(t -> passwordGenerator.matches(rawPassword, t.getPassword()))
                .orElseThrow(()->new NotFoundException("Trainee not found"));
    }
}