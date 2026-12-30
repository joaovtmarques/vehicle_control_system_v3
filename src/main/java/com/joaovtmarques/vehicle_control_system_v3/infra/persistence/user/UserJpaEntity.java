package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.user;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "auth_user_id", unique = true)
  private UUID authUserId;

  @Column(name = "created_by_auth_user_id", nullable = false, updatable = false)
  private UUID createdByAuthUserId;

  @Column(nullable = false)
  private String name;

  @Column(name = "war_name", nullable = false)
  private String warName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Rank rank;

  @Column(nullable = false, unique = true, length = 11, updatable = false)
  private String cpf;

  @Enumerated(EnumType.STRING)
  @Column(name = "military_organization", nullable = false)
  private MilitaryOrganization militaryOrganization;

  public UserJpaEntity() {
  }

  public UserJpaEntity(
      UUID id,
      UUID authUserId,
      UUID createdByAuthUserId,
      String name,
      String warName,
      Rank rank,
      String cpf,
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
}