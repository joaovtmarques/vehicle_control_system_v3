package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.delete;

import java.util.UUID;

public interface DeleteBadgeByIdUseCase {

  void execute(UUID badgeId, boolean isAdminOrMaster);

}
