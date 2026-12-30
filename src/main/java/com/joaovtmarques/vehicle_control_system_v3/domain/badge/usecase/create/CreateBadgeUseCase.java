package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public interface CreateBadgeUseCase {
  Badge execute(CreateBadgeCommand command);
}