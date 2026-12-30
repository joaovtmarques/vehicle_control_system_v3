package com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception;

public class UnauthorizedBadgeOperationException extends RuntimeException {
  public UnauthorizedBadgeOperationException(String message) {
    super(message);
  }
}