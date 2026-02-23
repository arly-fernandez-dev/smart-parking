package com.iag.smartpark.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class User {
    Long id;
    String firstName;
    String lastName;
    String phoneNumber;
    String email;
    String licensePlate;
    Occupation occupation;
}
