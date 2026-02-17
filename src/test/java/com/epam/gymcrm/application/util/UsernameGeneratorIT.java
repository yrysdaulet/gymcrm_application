package com.epam.gymcrm.application.util;

import com.epam.gymcrm.domain.model.Trainee;
import com.epam.gymcrm.domain.model.Trainer;
import com.epam.gymcrm.domain.model.TrainingType;
import com.epam.gymcrm.domain.repository.TraineeRepository;
import com.epam.gymcrm.domain.repository.TrainerRepository;
import com.epam.gymcrm.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class UsernameGeneratorIT {

    @Autowired
    UsernameGenerator generator;

    @Autowired
    TraineeRepository traineeRepo;

    @Autowired
    TrainerRepository trainerRepo;

    @Autowired
    UserRepository userRepo;

    @Test
    @DisplayName("Generate username for a new Trainer → base form")
    void generate_forTrainer_firstTime() {

        // trainer does not exist yet
        String username = generator.generate("Sam", "Smith");

        assertThat(username).isEqualTo("sam.smith");

    }

    @Test
    @DisplayName("Generate username for Trainee when a Trainer already has that username")
    void generate_forTrainee_collisionWithTrainer() {


        // first trainer exists
        trainerRepo.save(Trainer.builder()
                .username("sam.smith")
                .firstName("Sam")
                .lastName("Smith")
                .specialization(TrainingType.YOGA)
                .password("enc")
                .isActive(true)
                .build());

        // trainee with same first/last
        String username = generator.generate("Sam", "Smith");

        assertThat(username).isEqualTo("sam.smith1");
    }

    @Test
    @DisplayName("Generate username with multiple collisions across users → numeric increment")
    void generate_multipleCollisions() {

        trainerRepo.save(Trainer.builder()
                .username("eva.lee")
                .firstName("Eva")
                .lastName("Lee")
                .specialization(TrainingType.FITNESS)
                .password("enc")
                .isActive(true)
                .build());

        traineeRepo.save(Trainee.builder()
                .username("eva.lee1")
                .firstName("Eva")
                .lastName("Lee")
                .password("enc")
                .isActive(true)
                .build());

        traineeRepo.save(Trainee.builder()
                .username("eva.lee2")
                .firstName("Eva")
                .lastName("Lee")
                .password("enc")
                .isActive(true)
                .build());

        // next attempt
        String username = generator.generate("Eva", "Lee");
        assertThat(username).isEqualTo("eva.lee3");
    }
}
