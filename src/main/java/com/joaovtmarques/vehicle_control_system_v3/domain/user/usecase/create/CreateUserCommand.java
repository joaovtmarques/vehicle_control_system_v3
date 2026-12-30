package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public record CreateUserCommand(
    UUID authUserId,
    UUID createdByAuthUserId,
    String name,
    String warName,
    String rank,
    String cpf,
    String militaryOrganization) {

  public User toModel() {
    return User.create(
        authUserId,
        createdByAuthUserId,
        name,
        warName,
        Rank.fromString(rank),
        cpf,
        MilitaryOrganization.fromString(militaryOrganization));
  }
}