package com.joaovtmarques.vehicle_control_system_v3.domain.badge.model;

import java.util.Arrays;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeStatusException;

public enum BadgeStatus {
  PENDING("Pendente"),
  APPROVED("Aprovado"),
  REJECTED("Rejeitado");

  private final String description;

  BadgeStatus(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public static BadgeStatus fromString(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidBadgeStatusException("O status do selo não pode ser nulo ou vazio.");
    }

    String normalized = value.trim().toUpperCase();

    return Arrays.stream(values())
        .filter(status -> status.name().equals(normalized))
        .findFirst()
        .orElseThrow(() -> new InvalidBadgeStatusException(
            "Status inválido: '" + value + "'. Valores aceitos: " + Arrays.toString(values())));
  }
}