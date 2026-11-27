package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model;

import java.util.Arrays;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.InvalidVehicleTypeException;

public enum VehicleType {
  CAR("Carro"),
  MOTORCYCLE("Moto");

  private final String description;

  VehicleType(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public static VehicleType fromString(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidVehicleTypeException("O tipo de veículo não pode ser nulo ou vazio.");
    }

    String normalized = value.trim().toUpperCase();

    return Arrays.stream(values())
        .filter(org -> org.name().equals(normalized))
        .findFirst()
        .orElseThrow(() -> new InvalidVehicleTypeException(
            "Tipo de veículo inválido: '" + value + "'. Valores aceitos: " + Arrays.toString(values())));
  }

}
