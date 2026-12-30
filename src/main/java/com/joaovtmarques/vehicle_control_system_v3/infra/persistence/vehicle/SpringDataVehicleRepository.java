package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.vehicle;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataVehicleRepository extends JpaRepository<VehicleJpaEntity, UUID> {
  Optional<VehicleJpaEntity> findByLicensePlate(String licensePlate);

  List<VehicleJpaEntity> findByUserId(UUID userId);
}