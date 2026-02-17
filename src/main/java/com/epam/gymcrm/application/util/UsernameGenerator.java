package com.epam.gymcrm.application.util;


import com.epam.gymcrm.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UsernameGenerator {

    private final UserRepository userRepo;


    public String generate(String firstName, String lastName) {
        String base = (firstName + "." + lastName).toLowerCase();
        String candidate = base;
        int counter = 1;

        while (userRepo.existsByUsername(candidate)) {
            candidate = base + counter++;
        }

        log.info("Generated username: {}", candidate);
        return candidate;
    }

}