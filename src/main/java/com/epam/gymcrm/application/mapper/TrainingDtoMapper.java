package com.epam.gymcrm.application.mapper;

import com.epam.gymcrm.application.dto.training.TrainingDto;
import com.epam.gymcrm.domain.model.Training;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TrainingDtoMapper {

    @Mapping(target = "trainingId", ignore = true)
    Training toDomain(TrainingDto dto);

    @Mapping(target = "id", source = "trainingId")
    @Mapping(target = "traineeUsername", ignore = true)
    @Mapping(target = "trainerUsername", ignore = true)
    TrainingDto toDto(Training training);
}