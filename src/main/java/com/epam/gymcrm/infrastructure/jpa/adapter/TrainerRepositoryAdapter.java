package com.epam.gymcrm.infrastructure.jpa.adapter;

import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;
import com.epam.gymcrm.infrastructure.jpa.mapper.TrainerMapper;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaTrainerRepository;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TrainerRepositoryAdapter implements TrainerRepository {

    private final JpaUserRepository userRepo;
    private final JpaTrainerRepository trainerRepo;
    private final TrainerMapper trainerMapper;

    @Override
    public Trainer save(Trainer trainer) {
        UserEntity userEntity;
        TrainerEntity trainerEntity;
        if(trainer.getUserId()!=null){
            userEntity = userRepo.findById(trainer.getUserId())
                    .orElseThrow(()-> new NotFoundException("User not found"));
            trainerEntity = trainerRepo.findByUserUsername(trainer.getUsername())
                    .orElseThrow(()-> new NotFoundException("Trainer not found"));
            userEntity.setFirstName(trainer.getFirstName());
            userEntity.setLastName(trainer.getLastName());
            userEntity.setPassword(trainer.getPassword());
            userEntity.setIsActive(trainer.isActive());
            trainerEntity.setSpecialization(trainer.getSpecialization());
        }else{
            trainerEntity = trainerMapper.toEntity(trainer);
            userEntity = trainerEntity.getUser();
        }

        userRepo.save(userEntity);
        trainerEntity = trainerRepo.save(trainerEntity);

        return trainerMapper.toDomain(trainerEntity);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return trainerRepo.findByUserUsername(username).map(trainerMapper::toDomain);
    }

    @Override
    public List<Trainer> findAll() {
        return trainerRepo.findAll().stream()
                .map(trainerMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        return trainerRepo.findById(id).map(trainerMapper::toDomain);
    }

    @Override
    public boolean existsById(Long Id) {
        return trainerRepo.existsById(Id);
    }
}