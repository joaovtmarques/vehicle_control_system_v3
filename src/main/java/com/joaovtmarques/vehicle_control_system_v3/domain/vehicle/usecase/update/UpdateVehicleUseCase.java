package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface UpdateVehicleUseCase {
  Vehicle execute(UpdateVehicleCommand command);
}