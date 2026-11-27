package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all;

import java.util.List;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class ListAllVehiclesUseCaseImpl implements ListAllVehiclesUseCase {

  private final VehicleRepository vehicleRepository;

  public ListAllVehiclesUseCaseImpl(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @Override
  public List<Vehicle> execute() {
    return vehicleRepository.findAll();
  }

}
