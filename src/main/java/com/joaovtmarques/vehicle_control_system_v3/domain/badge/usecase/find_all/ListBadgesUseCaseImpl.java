package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.find_all;

import java.util.List;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

public class ListBadgesUseCaseImpl implements ListBadgesUseCase {

  private final BadgeRepository badgeRepository;

  public ListBadgesUseCaseImpl(BadgeRepository badgeRepository) {
    this.badgeRepository = badgeRepository;
  }

  public List<Badge> executeAll() {
    return badgeRepository.findAll();
  }

  public List<Badge> executeByCreator(UUID createdByAuthUserId) {
    return badgeRepository.findByCreatedByAuthUserId(createdByAuthUserId);
  }

  public List<Badge> executeDeletionRequests() {
    return badgeRepository.findByDeletionRequestedTrue();
  }
}