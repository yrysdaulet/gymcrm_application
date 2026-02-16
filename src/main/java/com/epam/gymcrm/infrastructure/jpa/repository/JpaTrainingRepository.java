package com.epam.gymcrm.infrastructure.jpa.repository;

import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.infrastructure.jpa.entity.TrainingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaTrainingRepository extends JpaRepository<TrainingEntity, Long> {

    @Query("""
        select t from TrainingEntity t
        where t.trainee.user.username = :traineeUsername
          and (:from is null or t.trainingDate >= :from)
          and (:to is null or t.trainingDate <= :to)
          and (:trainerName is null or concat(t.trainer.user.firstName, ' ', t.trainer.user.lastName) like %:trainerName%)
          and (:trainingType is null or t.trainingType = :trainingType)
        """)
    List<TrainingEntity> findByTraineeUsernameAndCriteria(
            @Param("traineeUsername") String traineeUsername,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("trainerName") String trainerName,
            @Param("trainingType") TrainingType trainingType);


    @Query("""
        select t from TrainingEntity t
        where t.trainer.user.username = :trainerUsername
          and (:from is null or t.trainingDate >= :from)
          and (:to is null or t.trainingDate <= :to)
          and (:traineeName is null or concat(t.trainee.user.firstName, ' ', t.trainee.user.lastName) like %:traineeName%)
        """)
    List<TrainingEntity> findByTrainerUsernameAndCriteria(
            @Param("trainerUsername") String trainerUsername,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("traineeName") String traineeName);


    void deleteByTraineeUserUsername(String traineeUsername);
}