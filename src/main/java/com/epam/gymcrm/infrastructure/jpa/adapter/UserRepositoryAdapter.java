package com.epam.gymcrm.infrastructure.jpa.adapter;

import com.epam.gymcrm.domain.repository.UserRepository;
import com.epam.gymcrm.infrastructure.jpa.entity.UserEntity;
import com.epam.gymcrm.infrastructure.jpa.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpaUserRepository;


    @Override
    public boolean existsByUsername(String username) {
        return jpaUserRepository.existsByUsername(username);
    }

    @Override
    public Optional<UserEntity> findByUsername(String username) {
        return jpaUserRepository.findByUsername(username);
    }

}
