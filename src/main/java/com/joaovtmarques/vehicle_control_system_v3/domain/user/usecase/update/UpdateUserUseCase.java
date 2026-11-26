package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface UpdateUserUseCase {

  User execute(UpdateUserCommand command);

}
