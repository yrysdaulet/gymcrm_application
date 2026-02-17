package com.epam.gymcrm.infrastructure.jpa.repository;

import com.epam.gymcrm.infrastructure.jpa.entity.TrainerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaTraineeTrainerRepository extends JpaRepository<TrainerEntity, Long> {

    @Query("""
        select t from TrainerEntity t
        where t not in (
            select tr from TraineeEntity te
            join te.trainers tr
            where te.user.username = :traineeUsername
        )
        """)

    List<TrainerEntity> findTrainersNotAssignedToTrainee(@Param("traineeUsername")String traineeUsername);

}