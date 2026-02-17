package com.epam.gymcrm;

import com.epam.gymcrm.application.dto.trainee.TraineeDto;
import com.epam.gymcrm.facade.GymFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;


@SpringBootApplication
public class GymApplication {
    private static final Logger log = LoggerFactory.getLogger(GymApplication.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx =
                SpringApplication.run(GymApplication.class, args);

        GymFacade facade = ctx.getBean(GymFacade.class);
        log.info("Sample trainee created with username: {}",
                facade.createTrainee(
                                TraineeDto.builder()
                                        .firstName("John")
                                        .lastName("Smith")
                                        .build())
                        .trainee().getUsername());
    }
}