package com.iag.smartpark.infrastructure.adapter.persistence;

import com.iag.smartpark.domain.model.User;
import com.iag.smartpark.domain.ports.out.UserRepositoryPort;
import com.iag.smartpark.infrastructure.adapter.persistence.entity.UserEntity;
import com.iag.smartpark.infrastructure.adapter.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public Optional<User> findByLicensePlate(String licensePlate) {
        return userJpaRepository.findByLicensePlate(licensePlate)
                .map(this::toModel);
    }

    private User toModel(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .phoneNumber(entity.getPhoneNumber())
                .email(entity.getEmail())
                .licensePlate(entity.getLicensePlate())
                .occupation(entity.getOccupation())
                .build();
    }
}