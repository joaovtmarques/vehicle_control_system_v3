package com.joaovtmarques.vehicle_control_system_v3.domain.document.exception;

public class UnauthorizedDocumentOperationException extends RuntimeException {
  public UnauthorizedDocumentOperationException(String message) {
    super(message);
  }
}