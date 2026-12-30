package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;

public interface RequestBadgeDeletionUseCase {

  Badge execute(RequestBadgeDeletionCommand command);

}
