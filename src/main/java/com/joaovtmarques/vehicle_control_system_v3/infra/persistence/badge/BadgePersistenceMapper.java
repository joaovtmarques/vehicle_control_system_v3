package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.badge;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public class BadgePersistenceMapper {

  private BadgePersistenceMapper() {
  }

  public static BadgeJpaEntity toEntity(Badge badge) {
    return new BadgeJpaEntity(
        badge.getId(),
        badge.getVehicleId(),
        badge.getUserId(),
        badge.getCreatedByAuthUserId(),
        badge.getBadgeNumber(),
        badge.getStatus(),
        badge.getRejectionReason(),
        badge.isDeletionRequested(),
        badge.getDeletionRequestReason(),
        badge.getReviewedByAuthUserId(),
        badge.getReviewedAt(),
        badge.getCreatedAt());
  }

  public static Badge toDomain(BadgeJpaEntity entity) {
    return Badge.restore(
        entity.getId(),
        entity.getVehicleId(),
        entity.getUserId(),
        entity.getCreatedByAuthUserId(),
        entity.getStatus(),
        entity.getBadgeNumber(),
        entity.getRejectionReason(),
        entity.isDeletionRequested(),
        entity.getDeletionRequestReason(),
        entity.getReviewedByAuthUserId(),
        entity.getReviewedAt(),
        entity.getCreatedAt());
  }
}