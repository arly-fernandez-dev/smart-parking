package com.iag.smartpark.infrastructure.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parking_spots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpotEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spot_number", nullable = false, unique = true)
    private Integer spotNumber;

    @Column(name = "has_electric_charger", nullable = false)
    private Boolean hasElectricCharger;

    @Column(name = "is_occupied", nullable = false)
    private Boolean isOccupied;
}