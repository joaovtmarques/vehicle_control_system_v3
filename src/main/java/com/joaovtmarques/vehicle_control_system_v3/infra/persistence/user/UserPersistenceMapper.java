package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.user;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public class UserPersistenceMapper {

  private UserPersistenceMapper() {
  }

  public static UserJpaEntity toEntity(User user) {
    return new UserJpaEntity(
        user.getId(),
        user.getAuthUserId(),
        user.getCreatedByAuthUserId(),
        user.getName(),
        user.getWarName(),
        user.getRank(),
        user.getCpf(),
        user.getMilitaryOrganization());
  }

  public static User toDomain(UserJpaEntity entity) {
    return User.restore(
        entity.getId(),
        entity.getAuthUserId(),
        entity.getCreatedByAuthUserId(),
        entity.getName(),
        entity.getWarName(),
        entity.getRank(),
        entity.getCpf(),
        entity.getMilitaryOrganization());
  }
}