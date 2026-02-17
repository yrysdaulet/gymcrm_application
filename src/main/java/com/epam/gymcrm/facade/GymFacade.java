package com.epam.gymcrm.facade;

import com.epam.gymcrm.application.dto.password.PasswordChangeDto;
import com.epam.gymcrm.application.dto.trainee.TraineeCreationResponse;
import com.epam.gymcrm.application.dto.trainee.TraineeDto;
import com.epam.gymcrm.application.dto.trainer.TrainerCreationResponse;
import com.epam.gymcrm.application.dto.trainer.TrainerDto;
import com.epam.gymcrm.application.dto.training.TrainingDto;
import com.epam.gymcrm.application.mapper.TraineeDtoMapper;
import com.epam.gymcrm.application.mapper.TrainerDtoMapper;
import com.epam.gymcrm.application.mapper.TrainingDtoMapper;
import com.epam.gymcrm.application.validation.OnCreate;
import com.epam.gymcrm.application.validation.OnUpdate;
import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.service.TraineeService;
import com.epam.gymcrm.domain.service.TrainerService;
import com.epam.gymcrm.domain.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    private final TraineeDtoMapper traineeMapper;
    private final TrainerDtoMapper trainerMapper;
    private final TrainingDtoMapper trainingMapper;


    public TraineeCreationResponse createTrainee(@Validated(OnCreate.class) TraineeDto dto) {
        Trainee trainee = traineeMapper.toDomainOnCreate(dto);
        var result = traineeService.create(trainee);
        return new TraineeCreationResponse(
                traineeMapper.toDto(result.trainee()),
                result.rawPassword()
        );
    }

    public TraineeDto findTrainee(String username, String rawPassword) {
        Trainee trainee = traineeService.findByUsername(username, rawPassword);
        return traineeMapper.toDto(trainee);
    }

    public TraineeDto updateTrainee(@Validated(OnUpdate.class) TraineeDto dto, String rawPassword) {
        Trainee trainee = traineeMapper.toDomainOnUpdate(dto);
        Trainee updated = traineeService.update(trainee, rawPassword);
        return traineeMapper.toDto(updated);
    }

    public void changeTraineePassword(PasswordChangeDto dto) {
        traineeService.changePassword(dto.getUsername(), dto.getOldPassword(), dto.getNewPassword());
    }

    public void activateTrainee(String username, String rawPassword, boolean active) {
        traineeService.activate(username, rawPassword, active);
    }

    public void deleteTrainee(String username, String rawPassword) {
        traineeService.delete(username, rawPassword);
    }

    public List<TrainingDto> getTraineeTrainings(String username, String rawPassword,
                                                 LocalDateTime from, LocalDateTime to,
                                                 String trainerName, TrainingType trainingType) {
        return traineeService.getTrainings(username, rawPassword, from, to, trainerName, trainingType)
                .stream()
                .map(trainingMapper::toDto)
                .toList();
    }

    public List<TrainerDto> getUnassignedTrainers(String username, String rawPassword) {
        return traineeService.getUnassignedTrainers(username, rawPassword)
                .stream()
                .map(trainerMapper::toDto)
                .toList();
    }

    public void updateTraineeTrainers(String username, String rawPassword, List<String> trainerUsernames) {
        traineeService.updateTrainers(username, rawPassword, trainerUsernames);
    }


    @Validated(OnCreate.class)
    public TrainerCreationResponse createTrainer(@Validated(OnCreate.class) TrainerDto dto) {
        Trainer trainer = trainerMapper.toDomainOnCreate(dto);
        var result = trainerService.create(trainer);
        return new TrainerCreationResponse(
                trainerMapper.toDto(result.trainer()),
                result.rawPassword()
        );
    }

    public TrainerDto findTrainer(String username, String rawPassword) {
        Trainer trainer = trainerService.findByUsername(username, rawPassword);
        return trainerMapper.toDto(trainer);
    }

    @Validated(OnUpdate.class)
    public TrainerDto updateTrainer(@Validated(OnUpdate.class) TrainerDto dto, String rawPassword) {
        var trainer = trainerMapper.toDomainOnUpdate(dto);
        var updated = trainerService.update(trainer, rawPassword);
        return trainerMapper.toDto(updated);
    }

    public void changeTrainerPassword(PasswordChangeDto dto) {
        trainerService.changePassword(dto.getUsername(), dto.getOldPassword(), dto.getNewPassword());
    }

    public void activateTrainer(String username, String rawPassword, boolean active) {
        trainerService.activate(username, rawPassword, active);
    }

    public List<TrainingDto> getTrainerTrainings(String username, String rawPassword,
                                                 LocalDateTime from, LocalDateTime to,
                                                 String traineeName) {
        return trainerService.getTrainings(username, rawPassword, from, to, traineeName)
                .stream()
                .map(trainingMapper::toDto)
                .toList();
    }

    public List<TrainerDto> findAllTrainers() {
        return trainerService.findAll()
                .stream()
                .map(trainerMapper::toDto)
                .toList();
    }


    @Validated(OnCreate.class)
    public TrainingDto createTraining(@Validated(OnCreate.class) TrainingDto dto) {
        var training = trainingMapper.toDomain(dto);
        var saved = trainingService.create(training, dto.getTraineeUsername(), dto.getTrainerUsername());
        return trainingMapper.toDto(saved);
    }
}