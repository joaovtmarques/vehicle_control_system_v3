package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;

public record CreateVehicleCommand(
    UUID userId,
    String licensePlate,
    String model,
    String color,
    String type) {

  public Vehicle toModel() {
    return Vehicle.create(
        userId,
        licensePlate,
        model,
        VehicleType.fromString(type),
        color);
  }
}