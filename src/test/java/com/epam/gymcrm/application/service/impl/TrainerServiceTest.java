package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.application.exception.AuthenticationException;
import com.epam.gymcrm.application.service.AuthenticationService;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.application.util.UsernameGenerator;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock TrainerRepository trainerRepo;
    @Mock TrainingRepository trainingRepo;
    @Mock AuthenticationService authService;
    @Mock UsernameGenerator usernameGenerator;
    @Mock PasswordGenerator passwordGenerator;

    @InjectMocks TrainerServiceImpl trainerService;

    final String USERNAME = "sam.smith";
    final String RAW_PASS  = "raw";

    /* ---------- 1. CREATE ---------- */
    @Test
    void create_success() {
        Trainer input = Trainer.builder().firstName("Sam").lastName("Smith")
                .specialization(TrainingType.FITNESS).build();
        when(usernameGenerator.generate(any(), any())).thenReturn(USERNAME);
        when(passwordGenerator.generate()).thenReturn(new PasswordGenerator.GeneratedPassword(RAW_PASS, "encoded"));

        Trainer saved = Trainer.builder().username(USERNAME).password("encoded").isActive(true).build();
        when(trainerRepo.save(input)).thenReturn(saved);

        Trainer result = trainerService.create(input).trainer();

        assertThat(result.getUsername()).isEqualTo(USERNAME);
        assertThat(result.getPassword()).isEqualTo("encoded");
        assertThat(result.isActive()).isTrue();
        verify(trainerRepo).save(input);
    }

    /* ---------- 5. FIND – auth fail ---------- */
    @Test
    void findByUsername_authFail() {
        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(false);
        assertThatExceptionOfType(AuthenticationException.class)
                .isThrownBy(() -> trainerService.findByUsername(USERNAME, RAW_PASS));
    }

    /* ---------- 5. FIND – success ---------- */
    @Test
    void findByUsername_success() {
        Trainer trainer = Trainer.builder().username(USERNAME).build();
        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(true);
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        Trainer result = trainerService.findByUsername(USERNAME, RAW_PASS);

        assertThat(result).isEqualTo(trainer);
    }

    /* ---------- 8. CHANGE PASSWORD ---------- */
    @Test
    void changePassword_success() {
        Trainer trainer = Trainer.builder().username(USERNAME).password("old").build();

        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(true);
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        trainerService.changePassword(USERNAME, RAW_PASS, "newRaw");

        assertThat(trainer.getPassword()).isEqualTo(passwordGenerator.encodePassword("newRaw"));
        verify(trainerRepo).save(trainer);
    }

    /* ---------- 9. UPDATE ---------- */
    @Test
    void update_success() {
        Trainer input = Trainer.builder().username(USERNAME).firstName("Samuel").build();
        Trainer existing = Trainer.builder().username(USERNAME).firstName("Sam").build();
        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(true);
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(existing));
        when(trainerRepo.save(existing)).thenReturn(existing);

        Trainer result = trainerService.update(input, RAW_PASS);

        assertThat(result.getFirstName()).isEqualTo("Samuel");
    }

    /* ---------- 12. ACTIVATE ---------- */
    @Test
    void activate_success() {
        Trainer trainer = Trainer.builder().username(USERNAME).isActive(false).build();
        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(true);
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainer));

        trainerService.activate(USERNAME, RAW_PASS, true);

        assertThat(trainer.isActive()).isTrue();
        verify(trainerRepo).save(trainer);
    }

    /* ---------- 15. TRAINER TRAININGS ---------- */
    @Test
    void getTrainings_success() {
        List<Training> list = List.of(mock(Training.class));
        when(authService.authenticateTrainer(USERNAME, RAW_PASS)).thenReturn(true);
        when(trainerRepo.findByUsername(USERNAME)).thenReturn(Optional.of(mock(Trainer.class)));
        when(trainingRepo.findByTrainerUsernameAndCriteria(USERNAME, null, null, null)).thenReturn(list);

        List<Training> result = trainerService.getTrainings(USERNAME, RAW_PASS, null, null, null);

        assertThat(result).isEqualTo(list);
    }

    /* ---------- findAll ---------- */
    @Test
    void findAll_success() {
        List<Trainer> list = List.of(mock(Trainer.class));
        when(trainerRepo.findAll()).thenReturn(list);

        List<Trainer> result = trainerService.findAll();

        assertThat(result).isEqualTo(list);
    }
}