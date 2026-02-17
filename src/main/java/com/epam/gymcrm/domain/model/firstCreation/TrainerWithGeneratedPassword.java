package com.epam.gymcrm.domain.model.firstCreation;

import com.epam.gymcrm.domain.model.Trainer;

public record TrainerWithGeneratedPassword(Trainer trainer, String rawPassword) {
}
