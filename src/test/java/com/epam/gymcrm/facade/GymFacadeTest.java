package com.epam.gymcrm.facade;

import com.epam.gymcrm.application.dto.password.PasswordChangeDto;
import com.epam.gymcrm.application.dto.trainee.TraineeDto;
import com.epam.gymcrm.application.dto.trainer.TrainerDto;
import com.epam.gymcrm.application.dto.training.TrainingDto;
import com.epam.gymcrm.application.mapper.TraineeDtoMapper;
import com.epam.gymcrm.application.mapper.TrainerDtoMapper;
import com.epam.gymcrm.application.mapper.TrainingDtoMapper;
import com.epam.gymcrm.domain.model.*;
import com.epam.gymcrm.domain.model.firstCreation.TraineeWithGeneratedPassword;
import com.epam.gymcrm.domain.model.firstCreation.TrainerWithGeneratedPassword;
import com.epam.gymcrm.domain.service.TraineeService;
import com.epam.gymcrm.domain.service.TrainerService;
import com.epam.gymcrm.domain.service.TrainingService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock TraineeService traineeService;
    @Mock TrainerService trainerService;
    @Mock TrainingService trainingService;

    @Mock TraineeDtoMapper traineeMapper;
    @Mock TrainerDtoMapper trainerMapper;
    @Mock TrainingDtoMapper trainingMapper;

    @InjectMocks GymFacade facade;

    /* ---------- TRAINEE ---------- */
    @Test
    void createTrainee() {
        TraineeDto dto = TraineeDto.builder().firstName("John").build();
        Trainee domain = Trainee.builder().firstName("John").build();
        Trainee saved = Trainee.builder().username("john.doe").build();
        TraineeDto response = TraineeDto.builder().username("john.doe").build();

        when(traineeMapper.toDomainOnCreate(dto)).thenReturn(domain);
        when(traineeService.create(domain)).thenReturn(new TraineeWithGeneratedPassword(saved, "rawPassword"));
        when(traineeMapper.toDto(saved)).thenReturn(response);

        TraineeDto result = facade.createTrainee(dto).trainee();

        assertThat(result.getUsername()).isEqualTo("john.doe");
        verify(traineeService).create(domain);
    }

    @Test
    void findTrainee() {
        Trainee domain = Trainee.builder().username("u").build();
        TraineeDto dto = TraineeDto.builder().username("u").build();
        when(traineeService.findByUsername("u", "raw")).thenReturn(domain);
        when(traineeMapper.toDto(domain)).thenReturn(dto);

        TraineeDto result = facade.findTrainee("u", "raw");

        assertThat(result.getUsername()).isEqualTo("u");
    }

    @Test
    void updateTrainee() {
        TraineeDto dto = TraineeDto.builder().firstName("Jane").build();
        Trainee domain = Trainee.builder().firstName("Jane").build();
        Trainee updated = Trainee.builder().firstName("Jane").build();
        TraineeDto response = TraineeDto.builder().firstName("Jane").build();

        when(traineeMapper.toDomainOnUpdate(dto)).thenReturn(domain);
        when(traineeService.update(domain, "raw")).thenReturn(updated);
        when(traineeMapper.toDto(updated)).thenReturn(response);

        TraineeDto result = facade.updateTrainee(dto, "raw");

        assertThat(result.getFirstName()).isEqualTo("Jane");
    }

    @Test
    void deleteTrainee() {
        facade.deleteTrainee("u", "raw");
        verify(traineeService).delete("u", "raw");
    }

    @Test
    void activateTrainee() {
        facade.activateTrainee("u", "raw", false);
        verify(traineeService).activate("u", "raw", false);
    }

    @Test
    void changeTraineePassword() {
        PasswordChangeDto dto = PasswordChangeDto.builder().username("u").build();
        facade.changeTraineePassword(dto);
        verify(traineeService).changePassword("u", dto.getOldPassword(), dto.getNewPassword());
    }

    @Test
    void getTraineeTrainings() {
        Training t = Training.builder().trainingId(1L).build();
        TrainingDto dto = TrainingDto.builder().id(1L).build();
        when(traineeService.getTrainings("u", "raw", null, null, null, null)).thenReturn(List.of(t));
        when(trainingMapper.toDto(t)).thenReturn(dto);

        List<TrainingDto> result = facade.getTraineeTrainings("u", "raw", null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getUnassignedTrainers() {
        Trainer tr = Trainer.builder().username("t").build();
        TrainerDto dto = TrainerDto.builder().username("t").build();
        when(traineeService.getUnassignedTrainers("u", "raw")).thenReturn(List.of(tr));
        when(trainerMapper.toDto(tr)).thenReturn(dto);

        List<TrainerDto> result = facade.getUnassignedTrainers("u", "raw");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("t");
    }

    @Test
    void updateTraineeTrainers() {
        facade.updateTraineeTrainers("u", "raw", List.of("t1", "t2"));
        verify(traineeService).updateTrainers("u", "raw", List.of("t1", "t2"));
    }

    /* ---------- TRAINER ---------- */
    @Test
    void createTrainer() {
        TrainerDto dto = TrainerDto.builder().firstName("Sam").build();
        Trainer domain = Trainer.builder().firstName("Sam").build();
        Trainer saved = Trainer.builder().username("sam.smith").build();
        TrainerDto resp = TrainerDto.builder().username("sam.smith").build();

        when(trainerMapper.toDomainOnCreate(dto)).thenReturn(domain);
        when(trainerService.create(domain)).thenReturn(new TrainerWithGeneratedPassword(saved, "rawPassword"));
        when(trainerMapper.toDto(saved)).thenReturn(resp);



        TrainerDto result = facade.createTrainer(dto).trainer();

        assertThat(result.getUsername()).isEqualTo("sam.smith");
    }

    @Test
    void findTrainer() {
        Trainer domain = Trainer.builder().username("u").build();
        TrainerDto dto = TrainerDto.builder().username("u").build();
        when(trainerService.findByUsername("u", "raw")).thenReturn(domain);
        when(trainerMapper.toDto(domain)).thenReturn(dto);

        TrainerDto result = facade.findTrainer("u", "raw");

        assertThat(result.getUsername()).isEqualTo("u");
    }

    @Test
    void updateTrainer() {
        TrainerDto dto = TrainerDto.builder().firstName("Samuel").build();
        Trainer domain = Trainer.builder().firstName("Samuel").build();
        Trainer updated = Trainer.builder().firstName("Samuel").build();
        TrainerDto resp = TrainerDto.builder().firstName("Samuel").build();

        when(trainerMapper.toDomainOnUpdate(dto)).thenReturn(domain);
        when(trainerService.update(domain, "raw")).thenReturn(updated);
        when(trainerMapper.toDto(updated)).thenReturn(resp);

        TrainerDto result = facade.updateTrainer(dto, "raw");

        assertThat(result.getFirstName()).isEqualTo("Samuel");
    }

    @Test
    void activateTrainer() {
        facade.activateTrainer("u", "raw", true);
        verify(trainerService).activate("u", "raw", true);
    }

    @Test
    void changeTrainerPassword() {
        PasswordChangeDto dto = PasswordChangeDto.builder().username("u").build();
        facade.changeTrainerPassword(dto);
        verify(trainerService).changePassword("u", dto.getOldPassword(), dto.getNewPassword());
    }

    @Test
    void getTrainerTrainings() {
        Training t = Training.builder().trainingId(2L).build();
        TrainingDto dto = TrainingDto.builder().id(2L).build();
        when(trainerService.getTrainings("u", "raw", null, null, null)).thenReturn(List.of(t));
        when(trainingMapper.toDto(t)).thenReturn(dto);

        List<TrainingDto> result = facade.getTrainerTrainings("u", "raw", null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(2L);
    }

    @Test
    void findAllTrainers() {
        Trainer tr = Trainer.builder().username("all").build();
        TrainerDto dto = TrainerDto.builder().username("all").build();
        when(trainerService.findAll()).thenReturn(List.of(tr));
        when(trainerMapper.toDto(tr)).thenReturn(dto);

        List<TrainerDto> result = facade.findAllTrainers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("all");
    }

    /* ---------- TRAINING ---------- */
    @Test
    void createTraining() {
        TrainingDto dto = TrainingDto.builder().trainingName("HIIT").build();
        Training domain = Training.builder().trainingName("HIIT").build();
        Training saved = Training.builder().trainingId(3L).build();
        TrainingDto resp = TrainingDto.builder().id(3L).build();

        when(trainingMapper.toDomain(dto)).thenReturn(domain);
        when(trainingService.create(eq(domain), isNull(), isNull()))
                .thenReturn(saved);
        when(trainingMapper.toDto(saved)).thenReturn(resp);

        TrainingDto result = facade.createTraining(dto);

        assertThat(result.getId()).isEqualTo(3L);
    }
}