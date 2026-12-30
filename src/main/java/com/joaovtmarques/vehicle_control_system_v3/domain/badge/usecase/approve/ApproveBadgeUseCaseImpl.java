package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

public class ApproveBadgeUseCaseImpl implements ApproveBadgeUseCase {

  private final BadgeRepository badgeRepository;

  public ApproveBadgeUseCaseImpl(BadgeRepository badgeRepository) {
    this.badgeRepository = badgeRepository;
  }

  public Badge execute(ApproveBadgeCommand command) {
    if (!command.isAdminOrMaster()) {
      throw new UnauthorizedBadgeOperationException("Apenas administradores podem aprovar selos.");
    }

    Badge badge = badgeRepository.findById(command.badgeId())
        .orElseThrow(() -> new BadgeNotFoundException("Selo não encontrado."));

    badge.approve(command.reviewedByAuthUserId());
    return badgeRepository.save(badge);
  }
}