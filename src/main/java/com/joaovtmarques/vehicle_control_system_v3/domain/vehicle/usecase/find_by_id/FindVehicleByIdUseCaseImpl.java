package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id;

import java.util.UUID;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class FindVehicleByIdUseCaseImpl implements FindVehicleByIdUseCase {

  private final VehicleRepository vehicleRepository;

  public FindVehicleByIdUseCaseImpl(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @Override
  public Vehicle execute(UUID id) {
    return vehicleRepository.findById(id)
        .orElseThrow(() -> new VehicleNotFoundException("Veículo com o ID " + id + " não encontrado."));
  }
}