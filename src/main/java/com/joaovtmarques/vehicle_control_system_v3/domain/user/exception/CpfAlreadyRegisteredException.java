package com.joaovtmarques.vehicle_control_system_v3.domain.user.exception;

public class CpfAlreadyRegisteredException extends RuntimeException {

  public CpfAlreadyRegisteredException(String message) {
    super(message);
  }

}
