package com.joaovtmarques.vehicle_control_system_v3.domain.document.model;

import java.util.Arrays;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.exception.InvalidDocumentTypeException;

public enum DocumentType {
  CNH("Carteira Nacional de Habilitação"),
  CRLV("Certificado de Registro e Licenciamento de Veículo");

  private final String description;

  DocumentType(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public static DocumentType fromString(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidDocumentTypeException("O tipo de documento não pode ser nulo ou vazio.");
    }

    String normalized = value.trim().toUpperCase();

    return Arrays.stream(values())
        .filter(type -> type.name().equals(normalized))
        .findFirst()
        .orElseThrow(() -> new InvalidDocumentTypeException(
            "Tipo de documento inválido: '" + value + "'. Valores aceitos: " + Arrays.toString(values())));
  }
}