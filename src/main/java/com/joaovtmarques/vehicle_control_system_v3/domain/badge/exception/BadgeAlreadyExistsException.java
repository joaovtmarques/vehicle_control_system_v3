package com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception;

public class BadgeAlreadyExistsException extends RuntimeException {
  public BadgeAlreadyExistsException(String message) {
    super(message);
  }
}