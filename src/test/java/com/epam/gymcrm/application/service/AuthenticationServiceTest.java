package com.epam.gymcrm.application.service;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.application.service.AuthenticationService;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private TraineeRepository traineeRepo;

    @Mock
    private TrainerRepository trainerRepo;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private AuthenticationService authenticationService;

    private static final String USERNAME = "eva.garcia";
    private static final String RAW_PASS = "secret";
    private static final String HASHED_PASS = "hashed";

    // --- Trainee tests ---

    @Test
    void authenticateTrainee_success() {
        Trainee trainee = Trainee.builder().username(USERNAME).password(HASHED_PASS).build();
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(passwordGenerator.matches(RAW_PASS, HASHED_PASS)).thenReturn(true);

        boolean result = authenticationService.authenticateTrainee(USERNAME, RAW_PASS);

        assertThat(result).isTrue();
    }

    @Test
    void authenticateTrainee_invalidPassword() {
        Trainee trainee = Trainee.builder().username(USERNAME).password(HASHED_PASS).build();
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(passwordGenerator.matches(RAW_PASS, HASHED_PASS)).thenReturn(false);

        boolean result = authenticationService.authenticateTrainee(USERNAME, RAW_PASS);

        assertThat(result).isFalse();
    }

    @Test
    void authenticateTrainee_notFound() {
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.authenticateTrainee(USERNAME, RAW_PASS))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Trainee not found");
    }

    // --- Trainer tests ---

    @Test
    void authenticateTrainer_success() {
        Trainer trainer = Trainer.builder().username(USERNAME).password(HASHED_PASS).build();
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));
        when(passwordGenerator.matches(RAW_PASS, HASHED_PASS)).thenReturn(true);

        boolean result = authenticationService.authenticateTrainer(USERNAME, RAW_PASS);

        assertThat(result).isTrue();
    }

    @Test
    void authenticateTrainer_invalidPassword() {
        Trainer trainer = Trainer.builder().username(USERNAME).password(HASHED_PASS).build();
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));
        when(passwordGenerator.matches(RAW_PASS, HASHED_PASS)).thenReturn(false);

        boolean result = authenticationService.authenticateTrainer(USERNAME, RAW_PASS);

        assertThat(result).isFalse();
    }

    @Test
    void authenticateTrainer_notFound() {
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.authenticateTrainer(USERNAME, RAW_PASS))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Trainee not found"); // note: message is "Trainee not found"
    }
}