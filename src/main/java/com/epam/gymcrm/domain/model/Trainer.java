package com.epam.gymcrm.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class Trainer extends User {
    private long trainerId;
    private TrainingType specialization;
}