package com.epam.gymcrm.application.dto.trainee;

import com.epam.gymcrm.application.validation.OnCreate;
import com.epam.gymcrm.application.validation.OnUpdate;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraineeDto {

    private String username;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    @Size(max = 50)
    private String firstName;

    @NotBlank(groups = {OnCreate.class, OnUpdate.class})
    @Size(max = 50)
    private String lastName;

    @Past(groups = {OnCreate.class, OnUpdate.class})
    private LocalDate dateOfBirth;

    @Size(max = 500)
    private String address;

    @NotNull(groups = OnUpdate.class)
    private Boolean isActive;

    private String password;

}