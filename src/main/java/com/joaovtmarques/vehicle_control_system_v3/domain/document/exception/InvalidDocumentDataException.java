package com.joaovtmarques.vehicle_control_system_v3.domain.document.exception;

public class InvalidDocumentDataException extends RuntimeException {
  public InvalidDocumentDataException(String message) {
    super(message);
  }
}