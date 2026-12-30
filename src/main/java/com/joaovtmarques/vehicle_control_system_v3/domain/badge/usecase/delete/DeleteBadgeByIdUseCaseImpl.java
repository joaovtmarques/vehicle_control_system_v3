package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.delete;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.UnauthorizedBadgeOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;

public class DeleteBadgeByIdUseCaseImpl implements DeleteBadgeByIdUseCase {

  private final BadgeRepository badgeRepository;

  public DeleteBadgeByIdUseCaseImpl(BadgeRepository badgeRepository) {
    this.badgeRepository = badgeRepository;
  }

  public void execute(UUID badgeId, boolean isAdminOrMaster) {
    if (!isAdminOrMaster) {
      throw new UnauthorizedBadgeOperationException("Apenas administradores podem excluir selos definitivamente.");
    }

    badgeRepository.findById(badgeId)
        .orElseThrow(() -> new BadgeNotFoundException("Selo não encontrado."));

    badgeRepository.deleteById(badgeId);
  }
}