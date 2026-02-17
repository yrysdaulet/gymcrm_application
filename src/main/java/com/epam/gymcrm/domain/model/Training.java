package com.epam.gymcrm.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder(toBuilder = true)
public class Training {
    private Long trainingId;
    private String trainingName;
    private TrainingType trainingType;
    private LocalDateTime trainingDate;
    private int trainingDuration;
    private Long traineeId;
    private Long trainerId;
}