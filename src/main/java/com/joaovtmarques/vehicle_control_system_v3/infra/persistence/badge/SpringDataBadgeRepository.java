package com.joaovtmarques.vehicle_control_system_v3.infra.persistence.badge;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;

public interface SpringDataBadgeRepository extends JpaRepository<BadgeJpaEntity, UUID> {
  Optional<BadgeJpaEntity> findByVehicleId(UUID vehicleId);

  List<BadgeJpaEntity> findByCreatedByAuthUserId(UUID createdByAuthUserId);

  List<BadgeJpaEntity> findByUserId(UUID userId);

  List<BadgeJpaEntity> findByStatus(BadgeStatus status);

  List<BadgeJpaEntity> findByDeletionRequestedTrue();

  @Query("SELECT COALESCE(MAX(b.badgeNumber), 0) FROM BadgeJpaEntity b")
  Integer findMaxBadgeNumber();
}