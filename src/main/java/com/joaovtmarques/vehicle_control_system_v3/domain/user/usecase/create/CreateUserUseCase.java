package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface CreateUserUseCase {

  User execute(CreateUserCommand command);

}
