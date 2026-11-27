package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import java.util.Objects;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;

public class User {

  private final UUID id;
  private UUID authUserId;
  private String name;
  private String warName;
  private final String cpf;
  private MilitaryOrganization militaryOrganization;

  private User(UUID id, UUID authUserId, String name, String warName, String cpf,
      MilitaryOrganization militaryOrganization) {
    this.id = id;
    this.authUserId = authUserId;
    this.name = name;
    this.warName = warName;
    this.cpf = cpf;
    this.militaryOrganization = militaryOrganization;
  }

  public static User create(UUID authUserId, String name, String warName, String cpf,
      MilitaryOrganization militaryOrganization) {
    if (name == null || name.isBlank()) {
      throw new InvalidUserDataException("O nome completo é obrigatório.");
    }
    if (warName == null || warName.isBlank()) {
      throw new InvalidUserDataException("O nome de guerra é obrigatório.");
    }
    String sanitizedCpf = sanitizeAndValidateCpf(cpf);
    if (militaryOrganization == null) {
      throw new InvalidUserDataException("A Organização Militar é obrigatória.");
    }

    return new User(
        null,
        authUserId,
        name.trim(),
        warName.trim(),
        sanitizedCpf,
        militaryOrganization);
  }

  public static User restore(UUID id, UUID authUserId, String name, String warName, String cpf,
      MilitaryOrganization militaryOrganization) {
    return new User(id, authUserId, name, warName, cpf, militaryOrganization);
  }

  public void linkAuthAccount(UUID authUserId) {
    if (authUserId == null) {
      throw new InvalidUserDataException("O ID da conta de autenticação não pode ser nulo.");
    }
    this.authUserId = authUserId;
  }

  public void updateMilitaryInfo(String name, String warName, MilitaryOrganization militaryOrganization) {
    if (name == null || name.isBlank()) {
      throw new InvalidUserDataException("O nome completo é obrigatório.");
    }
    if (warName == null || warName.isBlank()) {
      throw new InvalidUserDataException("O nome de guerra é obrigatório.");
    }
    if (militaryOrganization == null) {
      throw new InvalidUserDataException("A Organização Militar é obrigatória.");
    }

    this.name = name.trim();
    this.warName = warName.trim();
    this.militaryOrganization = militaryOrganization;
  }

  public static String sanitizeAndValidateCpf(String cpf) {
    if (cpf == null || cpf.isBlank()) {
      throw new InvalidUserDataException("O CPF é obrigatório.");
    }
    String digits = cpf.replaceAll("\\D", "");
    if (digits.length() != 11) {
      throw new InvalidUserDataException("O CPF deve conter 11 dígitos numéricos.");
    }
    return digits;
  }

  public UUID getId() {
    return id;
  }

  public UUID getAuthUserId() {
    return authUserId;
  }

  public String getName() {
    return name;
  }

  public String getWarName() {
    return warName;
  }

  public String getCpf() {
    return cpf;
  }

  public MilitaryOrganization getMilitaryOrganization() {
    return militaryOrganization;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    User user = (User) o;
    return Objects.equals(id, user.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}