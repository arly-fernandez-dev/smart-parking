package com.iag.smartpark.domain.ports.out;

import com.iag.smartpark.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByLicensePlate(String licensePlate);
}
