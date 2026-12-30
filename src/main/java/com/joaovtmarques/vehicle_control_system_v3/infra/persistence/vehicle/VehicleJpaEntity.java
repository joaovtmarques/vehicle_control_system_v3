package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.vehicle;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicles")
public class VehicleJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "license_plate", nullable = false, unique = true, length = 7)
  private String licensePlate;

  @Column(nullable = false)
  private String model;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private VehicleType type;

  @Column(nullable = false)
  private String color;

  public VehicleJpaEntity() {
  }

  public VehicleJpaEntity(UUID id, UUID userId, String licensePlate, String model, VehicleType type, String color) {
    this.id = id;
    this.userId = userId;
    this.licensePlate = licensePlate;
    this.model = model;
    this.type = type;
    this.color = color;
  }

  public UUID getId() {
    return id;
  }

  public UUID getUserId() {
    return userId;
  }

  public String getLicensePlate() {
    return licensePlate;
  }

  public String getModel() {
    return model;
  }

  public VehicleType getType() {
    return type;
  }

  public String getColor() {
    return color;
  }
}