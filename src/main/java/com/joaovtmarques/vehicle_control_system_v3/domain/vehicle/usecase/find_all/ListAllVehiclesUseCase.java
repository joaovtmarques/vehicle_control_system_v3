package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all;

import java.util.List;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;

public interface ListAllVehiclesUseCase {

  List<Vehicle> execute();

}
