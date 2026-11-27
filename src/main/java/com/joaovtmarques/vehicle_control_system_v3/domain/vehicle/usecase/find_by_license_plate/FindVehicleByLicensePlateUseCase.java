package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface FindVehicleByLicensePlateUseCase {
  Vehicle execute(String licensePlate);
}