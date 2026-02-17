package com.epam.gymcrm.domain.service;

import com.epam.gymcrm.domain.model.Training;


public interface TrainingService {
    Training create(Training training, String traineeUsername, String trainerUsername);
}
