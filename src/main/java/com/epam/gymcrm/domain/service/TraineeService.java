package com.epam.gymcrm.domain.service;

import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.model.firstCreation.TraineeWithGeneratedPassword;

import java.time.LocalDateTime;
import java.util.List;

public interface TraineeService {

    TraineeWithGeneratedPassword create(Trainee trainee);
    Trainee findByUsername(String username, String rawPassword);
     void changePassword(String username, String oldRawPassword, String newRawPassword);
     Trainee update(Trainee trainee, String rawPassword);
     void activate(String username, String rawPassword, boolean active);
     void delete(String username, String rawPassword);
     List<Training> getTrainings(String username, String rawPassword,
                                         LocalDateTime from, LocalDateTime to,
                                         String trainerName, TrainingType trainingType);
     List<Trainer> getUnassignedTrainers(String username, String rawPassword);
     void updateTrainers(String username, String rawPassword, List<String> trainerUsernames);
}