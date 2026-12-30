package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.vehicle;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@Repository
public class VehicleRepositoryAdapter implements VehicleRepository {

  private final SpringDataVehicleRepository jpaRepository;

  public VehicleRepositoryAdapter(SpringDataVehicleRepository jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  @Override
  public Vehicle save(Vehicle vehicle) {
    VehicleJpaEntity saved = jpaRepository.save(VehiclePersistenceMapper.toEntity(vehicle));
    return VehiclePersistenceMapper.toDomain(saved);
  }

  @Override
  public Optional<Vehicle> findById(UUID id) {
    return jpaRepository.findById(id).map(VehiclePersistenceMapper::toDomain);
  }

  @Override
  public Optional<Vehicle> findByLicensePlate(String licensePlate) {
    return jpaRepository.findByLicensePlate(licensePlate).map(VehiclePersistenceMapper::toDomain);
  }

  @Override
  public List<Vehicle> findAll() {
    return jpaRepository.findAll().stream()
        .map(VehiclePersistenceMapper::toDomain)
        .toList();
  }

  @Override
  public void deleteById(UUID id) {
    jpaRepository.deleteById(id);
  }

  @Override
  public List<Vehicle> findByUserId(UUID userId) {
    return jpaRepository.findByUserId(userId).stream()
        .map(VehiclePersistenceMapper::toDomain)
        .toList();
  }
}