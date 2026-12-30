package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public interface RejectBadgeUseCase {

  Badge execute(RejectBadgeCommand command);

}
