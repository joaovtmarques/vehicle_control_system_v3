package com.joaovtmarques.vehicle_control_system_v3.domain.document.exception;

public class InvalidDocumentTypeException extends RuntimeException {
  public InvalidDocumentTypeException(String message) {
    super(message);
  }
}