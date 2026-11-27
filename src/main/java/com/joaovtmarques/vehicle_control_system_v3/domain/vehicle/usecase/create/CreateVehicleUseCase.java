package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface CreateVehicleUseCase {

  Vehicle execute(CreateVehicleCommand command);

}
