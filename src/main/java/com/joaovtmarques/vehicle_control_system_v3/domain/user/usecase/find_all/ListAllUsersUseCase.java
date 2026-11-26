package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all;

import java.util.List;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface ListAllUsersUseCase {

  List<User> execute();

}
