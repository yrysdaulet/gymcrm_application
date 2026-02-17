package com.epam.gymcrm.domain.model.firstCreation;

import com.epam.gymcrm.domain.model.Trainee;

public record TraineeWithGeneratedPassword(Trainee trainee, String rawPassword) {
}
