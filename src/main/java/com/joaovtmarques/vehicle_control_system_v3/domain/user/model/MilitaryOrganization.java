package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import java.util.Arrays;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidMilitaryOrganizationException;

public enum MilitaryOrganization {
  COMANDO_BRIGADA("Comando da Bda Inf Amv"),
  BATALHAO_INFANTARIA("6º BI Amv"),
  COMPANHIA_COMUNICACOES("12ª Cia Com Amv"),
  COMPANHIA_COMANDO("Cia Cmdo"),
  PEL_PE("12ª Pel PE"),
  CIA_PREC("2ª Cia Prec"),
  BASE_ADM("Base Adm");

  private final String description;

  MilitaryOrganization(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public static MilitaryOrganization fromString(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidMilitaryOrganizationException("A Organização Militar não pode ser nula ou vazia.");
    }

    String normalized = value.trim().toUpperCase();

    return Arrays.stream(values())
        .filter(org -> org.name().equals(normalized))
        .findFirst()
        .orElseThrow(() -> new InvalidMilitaryOrganizationException(
            "Organização Militar inválida: '" + value + "'. Valores aceitos: " + Arrays.toString(values())));
  }
}
