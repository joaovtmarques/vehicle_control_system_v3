package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.vehicle;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public class VehiclePersistenceMapper {

  private VehiclePersistenceMapper() {
  }

  public static VehicleJpaEntity toEntity(Vehicle vehicle) {
    return new VehicleJpaEntity(
        vehicle.getId(),
        vehicle.getUserId(),
        vehicle.getLicensePlate(),
        vehicle.getModel(),
        vehicle.getType(),
        vehicle.getColor());
  }

  public static Vehicle toDomain(VehicleJpaEntity entity) {
    return Vehicle.restore(
        entity.getId(),
        entity.getUserId(),
        entity.getLicensePlate(),
        entity.getModel(),
        entity.getType(),
        entity.getColor());
  }
}