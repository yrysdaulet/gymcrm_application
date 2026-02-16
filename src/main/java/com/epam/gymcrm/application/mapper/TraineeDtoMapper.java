package com.epam.gymcrm.application.mapper;

import com.epam.gymcrm.application.dto.trainee.TraineeDto;
import com.epam.gymcrm.domain.model.Trainee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TraineeDtoMapper {


    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Trainee toDomainOnCreate(TraineeDto dto);

    @Mapping(target = "password", ignore = true)
    Trainee toDomainOnUpdate(TraineeDto dto);

    @Mapping(target = "username", source = "username")
    @Mapping(target = "password", source = "password")
    @Mapping(target = "isActive", source = "active")
    TraineeDto toDto(Trainee trainee);
}