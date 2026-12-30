package com.joaovtmarques.vehicle_control_system_v3.domain.document.exception;

public class DocumentNotFoundException extends RuntimeException {
  public DocumentNotFoundException(String message) {
    super(message);
  }
}