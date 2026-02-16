package com.epam.gymcrm.application.dto.trainer;

import com.epam.gymcrm.application.validation.OnCreate;
import com.epam.gymcrm.application.validation.OnUpdate;
import com.epam.gymcrm.domain.model.TrainingType;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainerDto {

    private String username;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    @Size(max = 50)
    private String firstName;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    @Size(max = 50)
    private String lastName;

    @NotNull(groups = {OnCreate.class, OnUpdate.class})
    private TrainingType specialization;

    @NotNull(groups = OnUpdate.class)
    private Boolean isActive;

    private String password;

}