package com.iag.smartpark.infrastructure.adapter.persistence.repository;

import com.iag.smartpark.infrastructure.adapter.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByLicensePlate(String licensePlate);
}