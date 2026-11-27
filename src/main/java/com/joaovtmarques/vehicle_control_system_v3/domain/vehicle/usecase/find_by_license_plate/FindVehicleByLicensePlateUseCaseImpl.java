package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class FindVehicleByLicensePlateUseCaseImpl implements FindVehicleByLicensePlateUseCase {

  private final VehicleRepository vehicleRepository;

  public FindVehicleByLicensePlateUseCaseImpl(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @Override
  public Vehicle execute(String licensePlate) {
    String sanitizedPlate = Vehicle.sanitizeAndValidatePlate(licensePlate);
    return vehicleRepository.findByLicensePlate(sanitizedPlate)
        .orElseThrow(
            () -> new VehicleNotFoundException("Veículo com a placa '" + sanitizedPlate + "' não encontrado."));
  }
}