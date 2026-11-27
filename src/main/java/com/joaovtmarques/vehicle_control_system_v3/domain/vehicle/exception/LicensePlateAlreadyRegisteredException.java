package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception;

public class LicensePlateAlreadyRegisteredException extends RuntimeException {

  public LicensePlateAlreadyRegisteredException(String message) {
    super(message);
  }

}
