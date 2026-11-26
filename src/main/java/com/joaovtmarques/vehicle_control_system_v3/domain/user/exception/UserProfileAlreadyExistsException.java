package com.joaovtmarques.vehicle_control_system_v3.domain.user.exception;

public class UserProfileAlreadyExistsException extends RuntimeException {

  public UserProfileAlreadyExistsException(String message) {
    super(message);
  }

}
