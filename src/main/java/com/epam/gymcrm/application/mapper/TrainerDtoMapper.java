package com.epam.gymcrm.application.mapper;

import com.epam.gymcrm.application.dto.trainer.TrainerDto;
import com.epam.gymcrm.domain.model.Trainer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TrainerDtoMapper {

    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Trainer toDomainOnCreate(TrainerDto dto);

    @Mapping(target = "password", ignore = true)
    Trainer toDomainOnUpdate(TrainerDto dto);

    @Mapping(target = "username", source = "username")
    @Mapping(target = "password", source = "password")
    @Mapping(target = "isActive", source = "active")
    TrainerDto toDto(Trainer trainer);
}