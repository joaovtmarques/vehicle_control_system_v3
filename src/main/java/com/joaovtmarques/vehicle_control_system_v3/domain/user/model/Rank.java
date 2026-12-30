package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import java.util.Arrays;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidRankException;

public enum Rank {
  GEN_BDA("Gen Bda"),
  CEL("Cel"),
  TEN_CEL("Ten Cel"),
  MAJ("Maj"),
  CAP("Cap"),
  TEN_2("2º Ten"),
  TEN_1("1º Ten"),
  ASP_OF("Asp Of"),
  STEN("Sten"),
  SGT_1("1ºSgt"),
  SGT_2("2ºSgt"),
  SGT_3("3ºSgt"),
  CB("Cb"),
  SD_EP("Sd EP"),
  SD_EV("Sd EV");

  private final String description;

  Rank(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public static Rank fromString(String value) {
    if (value == null || value.isBlank()) {
      throw new InvalidRankException("O Posto/Graduação não pode ser nulo ou vazio.");
    }

    String normalized = value.trim().toUpperCase();

    return Arrays.stream(values())
        .filter(org -> org.name().equals(normalized))
        .findFirst()
        .orElseThrow(() -> new InvalidRankException(
            "Posto/Graduação inválida: '" + value + "'. Valores aceitos: " + Arrays.toString(values())));
  }
}
