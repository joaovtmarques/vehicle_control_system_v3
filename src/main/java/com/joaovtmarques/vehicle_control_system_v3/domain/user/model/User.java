package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import java.util.Objects;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;

public class User {

  private final UUID id;
  private UUID authUserId;
  private final UUID createdByAuthUserId;
  private String name;
  private String warName;
  private Rank rank;
  private final String cpf;
  private MilitaryOrganization militaryOrganization;

  private User(UUID id, UUID authUserId, UUID createdByAuthUserId, String name, String warName, Rank rank, String cpf,
      MilitaryOrganization militaryOrganization) {
    this.id = id;
    this.authUserId = authUserId;
    this.createdByAuthUserId = createdByAuthUserId;
    this.name = name;
    this.warName = warName;
    this.rank = rank;
    this.cpf = cpf;
    this.militaryOrganization = militaryOrganization;
  }

  public static User create(UUID authUserId, UUID createdByAuthUserId, String name, String warName, Rank rank,
      String cpf, MilitaryOrganization militaryOrganization) {
    if (createdByAuthUserId == null) {
      throw new InvalidUserDataException("O ID do operador responsável pelo cadastro é obrigatório.");
    }
    if (name == null || name.isBlank()) {
      throw new InvalidUserDataException("O nome completo é obrigatório.");
    }
    if (warName == null || warName.isBlank()) {
      throw new InvalidUserDataException("O nome de guerra é obrigatório.");
    }
    if (rank == null) {
      throw new InvalidUserDataException("O Posto/Graduação é obrigatório.");
    }
    String sanitizedCpf = sanitizeAndValidateCpf(cpf);
    if (militaryOrganization == null) {
      throw new InvalidUserDataException("A Organização Militar é obrigatória.");
    }

    return new User(
        null,
        authUserId,
        createdByAuthUserId,
        name.trim(),
        warName.trim(),
        rank,
        sanitizedCpf,
        militaryOrganization);
  }

  public static User restore(UUID id, UUID authUserId, UUID createdByAuthUserId, String name, String warName, Rank rank,
      String cpf, MilitaryOrganization militaryOrganization) {
    return new User(id, authUserId, createdByAuthUserId, name, warName, rank, cpf, militaryOrganization);
  }

  public void linkAuthAccount(UUID authUserId) {
    if (authUserId == null) {
      throw new InvalidUserDataException("O ID da conta de autenticação não pode ser nulo.");
    }
    this.authUserId = authUserId;
  }

  public void updateMilitaryInfo(String name, String warName, Rank rank, MilitaryOrganization militaryOrganization) {
    if (name == null || name.isBlank()) {
      throw new InvalidUserDataException("O nome completo é obrigatório.");
    }
    if (warName == null || warName.isBlank()) {
      throw new InvalidUserDataException("O nome de guerra é obrigatório.");
    }
    if (rank == null) {
      throw new InvalidUserDataException("O Posto/Graduação é obrigatório.");
    }
    if (militaryOrganization == null) {
      throw new InvalidUserDataException("A Organização Militar é obrigatória.");
    }

    this.name = name.trim();
    this.warName = warName.trim();
    this.rank = rank;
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

  public UUID getCreatedByAuthUserId() {
    return createdByAuthUserId;
  }

  public String getName() {
    return name;
  }

  public String getWarName() {
    return warName;
  }

  public Rank getRank() {
    return rank;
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