package com.epam.gymcrm.application.dto.training;

import com.epam.gymcrm.application.validation.OnCreate;
import com.epam.gymcrm.domain.model.TrainingType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingDto {

    private Long id;

    @NotBlank(groups = OnCreate.class)
    @Size(max = 100)
    private String trainingName;

    @NotBlank(groups = OnCreate.class)
    private String traineeUsername;

    @NotBlank(groups = OnCreate.class)
    private String trainerUsername;

    @NotNull(groups = OnCreate.class)
    private TrainingType trainingType;

    @Future(groups = OnCreate.class)
    private LocalDateTime trainingDate;

    @Positive(groups = OnCreate.class)
    private Integer trainingDuration; // minutes
}