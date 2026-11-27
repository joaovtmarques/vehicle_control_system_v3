package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface VehicleRepository {

  Vehicle save(Vehicle vehicle);

  Optional<Vehicle> findById(UUID id);

  Optional<Vehicle> findByLicensePlate(String licensePlate);

  List<Vehicle> findByUserId(UUID userId);

  List<Vehicle> findAll();

  void deleteById(UUID id);
}