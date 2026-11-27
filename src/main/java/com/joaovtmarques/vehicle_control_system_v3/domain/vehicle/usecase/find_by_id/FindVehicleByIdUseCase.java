package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id;

import java.util.UUID;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface FindVehicleByIdUseCase {
  Vehicle execute(UUID id);
}