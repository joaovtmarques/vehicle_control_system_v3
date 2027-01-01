package com.joaovtmarques.vehicle_control_system_v3.infra.web.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.DocumentNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.InvalidVehicleDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  public record ApiError(int status, String error, String message, LocalDateTime timestamp) {
  }

  @ExceptionHandler({
      UserNotFoundException.class,
      VehicleNotFoundException.class,
      DocumentNotFoundException.class,
      BadgeNotFoundException.class
  })
  public ResponseEntity<ApiError> handleNotFound(RuntimeException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler({
      BadgeAlreadyExistsException.class
  })
  public ResponseEntity<ApiError> handleConflict(RuntimeException ex) {
    return build(HttpStatus.CONFLICT, ex.getMessage());
  }

  @ExceptionHandler({
      UnauthorizedBadgeOperationException.class
  })
  public ResponseEntity<ApiError> handleForbidden(RuntimeException ex) {
    return build(HttpStatus.FORBIDDEN, ex.getMessage());
  }

  @ExceptionHandler({
      InvalidUserDataException.class,
      InvalidVehicleDataException.class,
      InvalidDocumentDataException.class,
      InvalidBadgeDataException.class
  })
  public ResponseEntity<ApiError> handleBadRequest(RuntimeException ex) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  private ResponseEntity<ApiError> build(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(
        new ApiError(status.value(), status.getReasonPhrase(), message, LocalDateTime.now()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
        .map(err -> err.getField() + ": " + err.getDefaultMessage())
        .collect(Collectors.joining("; "));
    return build(HttpStatus.BAD_REQUEST, message);
  }

}