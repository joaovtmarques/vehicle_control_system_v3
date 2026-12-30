package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

public class RejectBadgeUseCaseImpl implements RejectBadgeUseCase {

  private final BadgeRepository badgeRepository;

  public RejectBadgeUseCaseImpl(BadgeRepository badgeRepository) {
    this.badgeRepository = badgeRepository;
  }

  public Badge execute(RejectBadgeCommand command) {
    if (!command.isAdminOrMaster()) {
      throw new UnauthorizedBadgeOperationException("Apenas administradores podem rejeitar selos.");
    }

    Badge badge = badgeRepository.findById(command.badgeId())
        .orElseThrow(() -> new BadgeNotFoundException("Selo não encontrado."));

    badge.reject(command.reviewedByAuthUserId(), command.reason());
    return badgeRepository.save(badge);
  }
}