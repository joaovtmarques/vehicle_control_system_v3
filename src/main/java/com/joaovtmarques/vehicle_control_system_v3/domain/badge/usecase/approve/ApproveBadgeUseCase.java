package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public interface ApproveBadgeUseCase {

  Badge execute(ApproveBadgeCommand command);

}
