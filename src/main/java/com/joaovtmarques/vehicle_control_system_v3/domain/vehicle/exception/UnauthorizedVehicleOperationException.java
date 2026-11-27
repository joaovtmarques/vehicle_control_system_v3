package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception;

public class UnauthorizedVehicleOperationException extends RuntimeException {

  public UnauthorizedVehicleOperationException(String message) {
    super(message);
  }

}