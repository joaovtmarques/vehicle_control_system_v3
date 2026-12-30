package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

public class RequestBadgeDeletionUseCaseImpl {

  private final BadgeRepository badgeRepository;

  public RequestBadgeDeletionUseCaseImpl(BadgeRepository badgeRepository) {
    this.badgeRepository = badgeRepository;
  }

  public Badge execute(RequestBadgeDeletionCommand command) {
    Badge badge = badgeRepository.findById(command.badgeId())
        .orElseThrow(() -> new BadgeNotFoundException("Selo não encontrado."));

    if (!command.isAdminOrMaster() && !badge.getCreatedByAuthUserId().equals(command.requesterAuthUserId())) {
      throw new UnauthorizedBadgeOperationException(
          "Você só pode solicitar a exclusão de selos que você mesmo cadastrou.");
    }

    badge.requestDeletion(command.reason());
    return badgeRepository.save(badge);
  }
}