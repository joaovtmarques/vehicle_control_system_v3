package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model;

import java.util.Objects;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.InvalidVehicleDataException;

public class Vehicle {

  private final UUID id;
  private final UUID userId;
  private String licensePlate;
  private String model;
  private VehicleType type;
  private String color;

  private Vehicle(UUID id, UUID userId, String licensePlate, String model, VehicleType type, String color) {
    this.id = id;
    this.userId = userId;
    this.licensePlate = licensePlate;
    this.model = model;
    this.type = type;
    this.color = color;
  }

  public static Vehicle create(UUID userId, String licensePlate, String model, VehicleType type, String color) {
    if (userId == null) {
      throw new InvalidVehicleDataException("O ID do militar proprietário é obrigatório.");
    }
    String sanitizedPlate = sanitizeAndValidatePlate(licensePlate);
    if (model == null || model.isBlank()) {
      throw new InvalidVehicleDataException("O modelo do veículo é obrigatório.");
    }
    if (type == null) {
      throw new InvalidVehicleDataException("O tipo do veículo é obrigatório.");
    }
    if (color == null || color.isBlank()) {
      throw new InvalidVehicleDataException("A cor do veículo é obrigatória.");
    }

    return new Vehicle(
        null,
        userId,
        sanitizedPlate,
        model.trim(),
        type,
        color.trim());
  }

  public static Vehicle restore(UUID id, UUID userId, String licensePlate, String model, VehicleType type,
      String color) {
    return new Vehicle(id, userId, licensePlate, model, type, color);
  }

  public void updateInfo(String licensePlate, String model, VehicleType type, String color) {
    String sanitizedPlate = sanitizeAndValidatePlate(licensePlate);
    if (model == null || model.isBlank()) {
      throw new InvalidVehicleDataException("O modelo do veículo é obrigatório.");
    }
    if (type == null) {
      throw new InvalidVehicleDataException("O tipo do veículo é obrigatório.");
    }
    if (color == null || color.isBlank()) {
      throw new InvalidVehicleDataException("A cor do veículo é obrigatória.");
    }

    this.licensePlate = sanitizedPlate;
    this.model = model.trim();
    this.type = type;
    this.color = color.trim();
  }

  public static String sanitizeAndValidatePlate(String plate) {
    if (plate == null || plate.isBlank()) {
      throw new InvalidVehicleDataException("A placa do veículo é obrigatória.");
    }
    String normalized = plate.trim().toUpperCase().replace("-", "").replaceAll("\\s+", "");
    if (!normalized.matches("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$")) {
      throw new InvalidVehicleDataException("Placa inválida: '" + plate + "'. Use o formato ABC1234 ou ABC1D23.");
    }
    return normalized;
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

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null || getClass() != obj.getClass())
      return false;
    Vehicle other = (Vehicle) obj;
    return Objects.equals(id, other.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}