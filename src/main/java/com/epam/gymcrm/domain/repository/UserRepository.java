package com.epam.gymcrm.domain.repository;

import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;

import java.util.Optional;


public interface UserRepository {
    boolean existsByUsername(String username);

    Optional<UserEntity> findByUsername(String username);

}
