package com.epam.gymcrm.domain.service;

import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.firstCreation.TrainerWithGeneratedPassword;

import java.time.LocalDateTime;
import java.util.List;

public interface TrainerService {

    TrainerWithGeneratedPassword create(Trainer trainer);
    Trainer findByUsername(String username, String rawPassword);
    void changePassword(String username, String oldRawPassword, String newRawPassword);
    Trainer update(Trainer trainer, String rawPassword);
    void activate(String username, String rawPassword, boolean active);
    List<Training> getTrainings(String username, String rawPassword,
                                         LocalDateTime from, LocalDateTime to,
                                         String traineeName);
    List<Trainer> findAll();
}