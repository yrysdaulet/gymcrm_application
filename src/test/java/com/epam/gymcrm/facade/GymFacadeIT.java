package com.epam.gymcrm.facade;

import com.epam.gymcrm.application.dto.password.PasswordChangeDto;
import com.epam.gymcrm.application.dto.trainee.TraineeCreationResponse;
import com.epam.gymcrm.application.dto.trainee.TraineeDto;
import com.epam.gymcrm.application.dto.trainer.TrainerCreationResponse;
import com.epam.gymcrm.application.dto.trainer.TrainerDto;
import com.epam.gymcrm.application.dto.training.TrainingDto;
import com.epam.gymcrm.application.exception.NotFoundException;
import com.epam.gymcrm.domain.model.TrainingType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GymFacadeIT {

    @Autowired
    GymFacade facade;

    private String trainerUser;
    private String trainerPassword;


    /* 1. Create Trainer profile + generated username/password */
    @Test
    @Order(1)
    @DisplayName("01 Create trainer with generated credentials")
    void req01_createTrainer() {
        TrainerDto dto = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Sam").lastName("Smith")
                        .specialization(TrainingType.FITNESS).build()).trainer();
        assertThat(dto.getUsername()).isNotBlank().startsWith("sam.smith");
        assertThat(dto.getPassword()).isNotBlank();
    }

    /* 2. Create Trainee profile + generated username/password */
    @Test
    @Order(2)
    @DisplayName("02 Create trainee with generated credentials")
    void req02_createTrainee() {
        TraineeDto dto = facade.createTrainee(
                TraineeDto.builder()
                        .firstName("John").lastName("Doe")
                        .dateOfBirth(LocalDate.of(2000, 1, 1))
                        .address("221B").build()).trainee();
        assertThat(dto.getUsername()).isNotBlank().startsWith("john.doe");
        assertThat(dto.getPassword()).isNotBlank();
    }

    /* 3. Trainee username+password matching (auth) */
    @Test
    @Order(3)
    @DisplayName("03 Trainee auth – valid credentials")
    void req03_traineeAuth() {
        TraineeCreationResponse dto = facade.createTrainee(
                TraineeDto.builder().firstName("Auth").lastName("Test").build());
        String user = dto.trainee().getUsername();
        String pass = dto.rawPassword();

        assertThatNoException().isThrownBy(() -> facade.findTrainee(user, pass));
    }

    /* 4. Trainer username+password matching (auth) */
    @Test
    @Order(4)
    @DisplayName("04 Trainer auth – valid credentials")
    void req04_trainerAuth() {
        TrainerCreationResponse dto = facade.createTrainer(
                TrainerDto.builder().firstName("AuthT").lastName("TestT")
                        .specialization(TrainingType.YOGA).build());
        String user = dto.trainer().getUsername();
        String pass = dto.rawPassword();

        assertThatNoException().isThrownBy(() -> facade.findTrainer(user, pass));
    }

    /* 5. Select Trainer profile by username */
    @Test
    @Order(5)
    @DisplayName("05 Select trainer by username")
    void req05_selectTrainerByUsername() {
        TrainerCreationResponse dto = facade.createTrainer(
                TrainerDto.builder().firstName("Sel").lastName("Five")
                        .specialization(TrainingType.FITNESS).build());
        String user = dto.trainer().getUsername();
        String pass = dto.rawPassword();

        TrainerDto found = facade.findTrainer(user, pass);
        assertThat(found.getUsername()).isEqualTo(user);
    }

    /* 6. Select Trainee profile by username */
    @Test
    @Order(6)
    @DisplayName("06 Select trainee by username")
    void req06_selectTraineeByUsername() {
        TraineeCreationResponse dto = facade.createTrainee(
                TraineeDto.builder().firstName("Sel").lastName("Six").build());
        String user = dto.trainee().getUsername();
        String pass = dto.rawPassword();

        TraineeDto found = facade.findTrainee(user, pass);
        assertThat(found.getUsername()).isEqualTo(user);
    }

    /* 7. Change trainee password */
    @Test
    @Order(7)
    @DisplayName("07 Change trainee password")
    void req07_changeTraineePassword() {
        TraineeCreationResponse dto = facade.createTrainee(
                TraineeDto.builder().firstName("ChPass").lastName("Test").build());
        String user = dto.trainee().getUsername();
        String oldPass = dto.rawPassword();
        String newPass = "newPass123";

        facade.changeTraineePassword(PasswordChangeDto.builder()
                .username(user).oldPassword(oldPass).newPassword(newPass).build());

        assertThatNoException().isThrownBy(() -> facade.findTrainee(user, newPass));
    }

    /* 8. Change trainer password */
    @Test
    @Order(8)
    @DisplayName("08 Change trainer password")
    void req08_changeTrainerPassword() {
        TrainerCreationResponse dto = facade.createTrainer(
                TrainerDto.builder().firstName("ChTPwd").lastName("Test")
                        .specialization(TrainingType.FITNESS).build());
        String user = dto.trainer().getUsername();
        String oldPass = dto.rawPassword();
        String newPass = "newPass456";

        facade.changeTrainerPassword(PasswordChangeDto.builder()
                .username(user).oldPassword(oldPass).newPassword(newPass).build());

        assertThatNoException().isThrownBy(() -> facade.findTrainer(user, newPass));
    }

    /* 9. Update trainer profile */
    @Test
    @Order(9)
    @DisplayName("09 Update trainer profile")
    void req09_updateTrainerProfile() {
        TrainerCreationResponse dto = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Ups")
                        .lastName("T")
                        .specialization(TrainingType.FITNESS)
                        .build()
        );
        String user = dto.trainer().getUsername();
        String pass = dto.rawPassword();

        TrainerDto updated = facade.updateTrainer(
                TrainerDto.builder()
                        .username(user)
                        .firstName("Samuel")
                        .lastName("Smith")
                        .specialization(TrainingType.YOGA)
                        .build(),
                pass
        );

        assertThat(updated.getFirstName()).isEqualTo("Samuel");
    }


    /* 10. Update trainee profile */
    @Test
    @Order(10)
    @DisplayName("10 Update trainee profile")
    void req10_updateTraineeProfile() {
        TraineeCreationResponse dto = facade.createTrainee(
                TraineeDto.builder().firstName("Upd").lastName("T").build());
        System.out.println(dto.trainee().getUsername());
        TraineeDto updated = facade.updateTrainee(
                TraineeDto.builder()
                        .username(dto.trainee().getUsername())
                        .firstName("Jane").lastName("Doe")
                        .dateOfBirth(LocalDate.of(1999, 12, 31))
                        .address("Baker Street")
                        .isActive(true)
                        .build(),
                dto.rawPassword());

        assertThat(updated.getFirstName()).isEqualTo("Jane");
    }

    /* 11. Activate/De-activate trainee */
    @Test
    @Order(11)
    @DisplayName("11 Activate/de-activate trainee")
    void req11_activateTrainee() {
        TraineeCreationResponse dto = facade.createTrainee(
                TraineeDto.builder().firstName("Act").lastName("Test").build());
        String user = dto.trainee().getUsername();
        String pass = dto.rawPassword();

        facade.activateTrainee(user, pass, false);
        assertThat(facade.findTrainee(user, pass).getIsActive()).isFalse();

        facade.activateTrainee(user, pass, true);
        assertThat(facade.findTrainee(user, pass).getIsActive()).isTrue();
    }

    /* 12. Activate/De-activate trainer */
    @Test
    @Order(12)
    @DisplayName("12 Activate/de-activate trainer")
    void req12_activateTrainer() {
        TrainerCreationResponse dto = facade.createTrainer(
                TrainerDto.builder().firstName("ActT").lastName("Test")
                        .specialization(TrainingType.FITNESS).build());
        String user = dto.trainer().getUsername();
        String pass = dto.rawPassword();

        facade.activateTrainer(user, pass, false);
        assertThat(facade.findTrainer(user, pass).getIsActive()).isFalse();

        facade.activateTrainer(user, pass, true);
        assertThat(facade.findTrainer(user, pass).getIsActive()).isTrue();
    }

    /* 13. Delete trainee (hard delete + cascade trainings) */
    @Test
    @Order(13)
    @DisplayName("13 Delete trainee – hard delete with cascade")
    void req13_deleteTrainee() {
        // create trainer first
        TrainerCreationResponse trainerResp = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Coach")
                        .lastName("One")
                        .specialization(TrainingType.YOGA)
                        .build());
        String trainerUser = trainerResp.trainer().getUsername();

        // create trainee
        TraineeCreationResponse traineeResp = facade.createTrainee(
                TraineeDto.builder()
                        .firstName("Del")
                        .lastName("Me")
                        .build());
        String traineeUser = traineeResp.trainee().getUsername();
        String traineePass = traineeResp.rawPassword();

        facade.createTraining(TrainingDto.builder()
                .trainingName("Yoga")
                .traineeUsername(traineeUser)
                .trainerUsername(trainerUser)
                .trainingType(TrainingType.YOGA)
                .trainingDate(LocalDateTime.now().plusHours(1))
                .trainingDuration(60)
                .build());

        // delete trainee
        assertThatNoException().isThrownBy(() -> facade.deleteTrainee(traineeUser, traineePass));

        // verify trainee deleted
        assertThatExceptionOfType(NotFoundException.class)
                .isThrownBy(() -> facade.findTrainee(traineeUser, traineePass));
    }

    /* 14. Get Trainee Trainings List by criteria */
    @Test
    @Order(14)
    @DisplayName("14 Get trainee trainings – retrieve trainings by trainee username")
    void req14_getTraineeTrainings() {

        // create trainer first
        TrainerCreationResponse trainerResp = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Coach")
                        .lastName("Smith")
                        .specialization(TrainingType.YOGA)
                        .build());
        String trainerUser = trainerResp.trainer().getUsername();

        // create trainee
        TraineeCreationResponse traineeResp = facade.createTrainee(
                TraineeDto.builder()
                        .firstName("Alice")
                        .lastName("Johnson")
                        .build());
        String traineeUser = traineeResp.trainee().getUsername();
        String traineePass = traineeResp.rawPassword();

        // create training linked to both trainee and trainer
        facade.createTraining(TrainingDto.builder()
                .trainingName("Morning Yoga")
                .traineeUsername(traineeUser)
                .trainerUsername(trainerUser)
                .trainingType(TrainingType.YOGA)
                .trainingDate(LocalDateTime.now().plusHours(1))
                .trainingDuration(60)
                .build());

        // query trainee trainings
        List<TrainingDto> list = facade.getTraineeTrainings(
                traineeUser, traineePass, null, null, null, null);

        // verify
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getTrainingName()).isEqualTo("Morning Yoga");
    }

    /* 15. Get Trainer Trainings List by criteria */
    @Test
    @Order(15)
    @DisplayName("15 Get trainer trainings by criteria")
    void req15_getTrainerTrainings() {
        // create trainer first
        TrainerCreationResponse trainerResp = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Coach")
                        .lastName("Brown")
                        .specialization(TrainingType.FITNESS)
                        .build());
        String trainerUser = trainerResp.trainer().getUsername();
        String trainerPassword = trainerResp.rawPassword();

        // create trainee
        TraineeCreationResponse traineeResp = facade.createTrainee(
                TraineeDto.builder()
                        .firstName("Bob")
                        .lastName("Wilson")
                        .build());
        String traineeUser = traineeResp.trainee().getUsername();
        String traineePass = traineeResp.rawPassword();

        // create training linked to both trainee and trainer
        facade.createTraining(TrainingDto.builder()
                .trainingName("Evening Fitness")
                .traineeUsername(traineeUser)
                .trainerUsername(trainerUser)
                .trainingType(TrainingType.FITNESS)
                .trainingDate(LocalDateTime.now().plusHours(2))
                .trainingDuration(45)
                .build());

        // query trainer trainings
        List<TrainingDto> list = facade.getTrainerTrainings(trainerUser, trainerPassword, null, null, null);

        // verify
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getTrainingName()).isEqualTo("Evening Fitness");
    }

    /* 16. Add training */
    @Test
    @Order(16)
    @DisplayName("16 Add training")
    void req16_addTraining() {
        // create trainer first
        TrainerCreationResponse trainerResp = facade.createTrainer(
                TrainerDto.builder()
                        .firstName("Coach")
                        .lastName("Taylor")
                        .specialization(TrainingType.FITNESS)
                        .build());
        String trainerUser = trainerResp.trainer().getUsername();

        // create trainee
        TraineeCreationResponse traineeResp = facade.createTrainee(
                TraineeDto.builder()
                        .firstName("Carol")
                        .lastName("Brown")
                        .build());
        String traineeUser = traineeResp.trainee().getUsername();

        // create training linked to both trainee and trainer
        TrainingDto trainingDto = facade.createTraining(TrainingDto.builder()
                .trainingName("HIIT")
                .traineeUsername(traineeUser)
                .trainerUsername(trainerUser)
                .trainingType(TrainingType.FITNESS)
                .trainingDate(LocalDateTime.now().plusHours(1))
                .trainingDuration(30)
                .build());

        // verify training persisted
        assertThat(trainingDto.getId()).isNotNull();
    }

    /* 17. Get trainers list that are NOT assigned to trainee */
    @Test
    @Order(17)
    @DisplayName("17 Unassigned trainers for trainee")
    void req17_unassignedTrainers() {
        TraineeCreationResponse trainee = facade.createTrainee(
                TraineeDto.builder().firstName("David").lastName("Lee").build());
        String user = trainee.trainee().getUsername();
        String pass = trainee.rawPassword();

        List<TrainerDto> unassigned = facade.getUnassignedTrainers(user, pass);
        assertThat(unassigned).isNotEmpty();
        assertThat(unassigned).anyMatch(t -> t.getUsername().startsWith("sam"));
    }

    /* 18. Update trainee's trainers list */
    @Test
    @Order(18)
    @DisplayName("18 Update trainee trainers list")
    void req18_updateTraineeTrainers() {
        TraineeCreationResponse trainee = facade.createTrainee(
                TraineeDto.builder().firstName("Eva").lastName("Garcia").build());
        String user = trainee.trainee().getUsername();
        String pass = trainee.rawPassword();

        List<TrainerDto> before = facade.getUnassignedTrainers(user, pass);
        assertThat(before).isNotEmpty();

        String trainerToAssign = before.get(0).getUsername();
        facade.updateTraineeTrainers(user, pass, List.of(trainerToAssign));

        List<TrainerDto> after = facade.getUnassignedTrainers(user, pass);

        assertThat(after).extracting(TrainerDto::getUsername)
                .doesNotContain(trainerToAssign);
    }
}