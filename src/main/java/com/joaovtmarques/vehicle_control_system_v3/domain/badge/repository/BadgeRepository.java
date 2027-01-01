package com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;

public interface BadgeRepository {
  Badge save(Badge badge);

  Optional<Badge> findById(UUID id);

  Optional<Badge> findByVehicleId(UUID vehicleId);

  List<Badge> findAll();

  List<Badge> findByCreatedByAuthUserId(UUID createdByAuthUserId);

  List<Badge> findByUserId(UUID userId);

  List<Badge> findByStatus(BadgeStatus status);

  List<Badge> findByDeletionRequestedTrue();

  Integer findMaxBadgeNumber();

  void deleteById(UUID id);
}