package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.application.exception.AuthenticationException;
import com.epam.gymcrm.application.service.AuthenticationService;
import com.epam.gymcrm.application.util.PasswordGenerator;
import com.epam.gymcrm.application.util.UsernameGenerator;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TraineeTrainerRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import com.epam.gymcrm.infrastructure.jpa.mapper.TrainerMapper;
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
class TraineeServiceTest {

    @Mock TraineeRepository traineeRepo;
    @Mock TrainerRepository trainerRepo;
    @Mock TrainingRepository trainingRepo;
    @Mock TraineeTrainerRepository traineeTrainerRepo;
    @Mock AuthenticationService authService;
    @Mock UsernameGenerator usernameGenerator;
    @Mock PasswordGenerator passwordGenerator;
    @Mock TrainerMapper trainerMapper;

    @InjectMocks TraineeServiceImpl traineeService;

    final String USERNAME = "john.doe";
    final String PASSWORD = "encoded";
    final String RAW_PASS = "raw";


    /* ---------- 2. CREATE ---------- */
    @Test
    void create_success() {
        Trainee input = Trainee.builder().firstName("John").lastName("Doe").build();


        when(usernameGenerator.generate("John", "Doe")).thenReturn(USERNAME);
        when(passwordGenerator.generate()).thenReturn(new PasswordGenerator.GeneratedPassword(RAW_PASS, PASSWORD));

        Trainee saved = Trainee.builder().username(USERNAME).password(PASSWORD).isActive(true).build();
         when(traineeRepo.save(any())).thenReturn(saved);

        // when
        Trainee result = traineeService.create(input).trainee();

        // then
        assertThat(result.getUsername()).isEqualTo(USERNAME);
        assertThat(result.getPassword()).isEqualTo(PASSWORD);
        assertThat(result.isActive()).isTrue();
        verify(traineeRepo).save(input);
    }

    /* ---------- 6. FIND – auth fail ---------- */
    @Test
    void findByUsername_authFail() {
        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(false);
        assertThatExceptionOfType(AuthenticationException.class)
                .isThrownBy(() -> traineeService.findByUsername(USERNAME, RAW_PASS));
    }

    /* ---------- 6. FIND – success ---------- */
    @Test
    void findByUsername_success() {
        Trainee trainee = Trainee.builder().username(USERNAME).build();


        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        Trainee result = traineeService.findByUsername(USERNAME, RAW_PASS);

        assertThat(result).isEqualTo(trainee);
    }

    /* ---------- 7. CHANGE PASSWORD – wrong old ---------- */
    @Test
    void changePassword_wrongOld() {
        Trainee trainee = Trainee.builder()
                .username(USERNAME)
                .password("encodedOld")
                .build();
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        assertThatExceptionOfType(AuthenticationException.class)
                .isThrownBy(() -> traineeService.changePassword(USERNAME, RAW_PASS, "new"))
                .withMessage("Old password incorrect");


    }

    /* ---------- 7. CHANGE PASSWORD – success ---------- */
    @Test
    void changePassword_success() {
        Trainee trainee =  Trainee.builder().username(USERNAME).build();

        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);

        traineeService.changePassword(USERNAME, RAW_PASS, "newRaw");

        assertThat(trainee.getPassword()).isEqualTo(passwordGenerator.encodePassword("newRaw"));
        verify(traineeRepo).save(trainee);
    }

    /* ---------- 10. UPDATE ---------- */
        @Test
        void update_success() {
            Trainee input =  Trainee.builder().username(USERNAME).firstName("Jane").build();

            Trainee existing = Trainee.builder().username(USERNAME).firstName("John").build();

            when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
            when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(existing));
            when(traineeRepo.save(existing)).thenReturn(existing);

            Trainee result = traineeService.update(input, RAW_PASS);

            assertThat(result.getFirstName()).isEqualTo("Jane");
        }

    /* ---------- 11. ACTIVATE ---------- */
    @Test
    void activate_success() {
        Trainee trainee = Trainee.builder().username(USERNAME).isActive(true).build();
        trainee.setUsername(USERNAME);
        trainee.setActive(false);

        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        traineeService.activate(USERNAME, RAW_PASS, true);

        assertThat(trainee.isActive()).isTrue();
        verify(traineeRepo).save(trainee);
    }

    /* ---------- 13. DELETE ---------- */
    @Test
    void delete_success() {
        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
        traineeService.delete(USERNAME, RAW_PASS);
        verify(traineeRepo).deleteByUsername(USERNAME);
    }

    /* ---------- 14. TRAININGS ---------- */
    @Test
    void getTrainings_success() {
        Training t = Training.builder().build();
        List<Training> list = List.of(t);

        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(Trainee.builder().build()));
        when(trainingRepo.findByTraineeUsernameAndCriteria(eq(USERNAME), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(list);

        List<Training> result = traineeService.getTrainings(USERNAME, RAW_PASS, null, null, null, null);

        assertThat(result).isEqualTo(list);
    }

    /* ---------- 17. UNASSIGNED ---------- */
    @Test
    void getUnassignedTrainers_success() {
        TrainerEntity trainerEntity = mock(TrainerEntity.class);
        Trainer trainerDomain = mock(Trainer.class);

        when(authService.authenticateTrainee(USERNAME, RAW_PASS))
                .thenReturn(true);

        when(traineeTrainerRepo.findTrainersNotAssignedToTrainee(USERNAME))
                .thenReturn(List.of(trainerEntity));

        when(trainerMapper.toDomain(trainerEntity))
                .thenReturn(trainerDomain);

        // when
        List<Trainer> result = traineeService.getUnassignedTrainers(USERNAME, RAW_PASS);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(trainerDomain);

        verify(authService).authenticateTrainee(USERNAME, RAW_PASS);
        verify(traineeTrainerRepo).findTrainersNotAssignedToTrainee(USERNAME);
        verify(trainerMapper).toDomain(trainerEntity);
    }


    /* ---------- 18. UPDATE TRAINERS ---------- */
    @Test
    void updateTrainers_success() {
        Trainee trainee = Trainee.builder().build();
        trainee.setUsername(USERNAME);

        Trainer trainer = Trainer.builder().build();
        trainer.setUsername("sam.smith");

        when(authService.authenticateTrainee(USERNAME, RAW_PASS)).thenReturn(true);
        when(traineeRepo.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        when(trainerRepo.findByUsername("sam.smith")).thenReturn(Optional.of(trainer));

        traineeService.updateTrainers(USERNAME, RAW_PASS, List.of("sam.smith"));

        assertThat(trainee.getTrainers()).containsExactly(trainer);
        verify(traineeRepo).save(trainee);
    }
}