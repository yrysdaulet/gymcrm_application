package com.epam.gymcrm.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class Trainee extends User {
    private long traineeId;
    private LocalDate dateOfBirth;
    private String address;
    @Builder.Default
    private Set<Trainer> trainers = new HashSet<>();

}
