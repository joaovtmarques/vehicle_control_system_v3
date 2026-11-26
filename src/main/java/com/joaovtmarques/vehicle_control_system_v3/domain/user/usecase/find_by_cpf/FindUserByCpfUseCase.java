package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf;

import java.util.Optional;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;

public interface FindUserByCpfUseCase {
  Optional<User> execute(FindUserByCpfQuery query);
}