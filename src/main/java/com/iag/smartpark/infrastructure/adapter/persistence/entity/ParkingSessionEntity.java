package com.iag.smartpark.infrastructure.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSessionEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_plate", nullable = false, length = 20)
    private String licensePlate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_spot_id")
    private ParkingSpotEntity parkingSpot;

    @Column(name = "requires_electric_charger", nullable = false)
    private Boolean requiresElectricCharger;

    @Column(name = "entry_datetime", nullable = false)
    private LocalDateTime entryDateTime;

    @Column(name = "exit_datetime")
    private LocalDateTime exitDateTime;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "electric_charge_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal electricChargeFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SessionStatus status;

    @Column(name = "observations", columnDefinition = "TEXT")
    private String observations;

    public enum SessionStatus {
        ACTIVE, COMPLETED, CANCELLED
    }
}