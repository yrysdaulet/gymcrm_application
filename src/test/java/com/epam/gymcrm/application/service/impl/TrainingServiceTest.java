package com.epam.gymcrm.application.service.impl;

import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.Training;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.TrainingRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    TrainingRepository trainingRepo;
    @Mock
    TraineeRepository traineeRepo;
    @Mock
    TrainerRepository trainerRepo;

    @InjectMocks
    TrainingServiceImpl trainingService;

    @Test
    void create_success() {
        Training input = Training.builder()
                .trainingName("Yoga")
                .traineeId(10L)
                .trainerId(20L)
                .trainingType(TrainingType.YOGA)
                .trainingDate(LocalDateTime.now().plusDays(1))
                .trainingDuration(60)
                .build();

        Training saved = input.toBuilder().trainingId(1L).build();

        Trainee trainee = Trainee.builder().traineeId(10L).build();
        Trainer trainer = Trainer.builder().trainerId(20L).build();

        when(traineeRepo.findByUsername(anyString()))
                .thenReturn(Optional.of(trainee));

        when(trainerRepo.findByUsername(anyString()))
                .thenReturn(Optional.of(trainer));

        when(trainingRepo.save(any(Training.class)))
                .thenReturn(saved);

        // when
        Training result = trainingService.create(input, "user", "pass");

        // then
        assertThat(result.getTrainingId()).isEqualTo(1L);
        verify(trainingRepo).save(input);
    }
}