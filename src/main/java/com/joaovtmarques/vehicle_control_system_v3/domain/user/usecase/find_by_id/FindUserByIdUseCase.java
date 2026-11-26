package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface FindUserByIdUseCase {

  User execute(UUID userId);

}
