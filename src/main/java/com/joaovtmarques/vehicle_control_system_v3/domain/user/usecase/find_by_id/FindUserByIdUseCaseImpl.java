package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id;

import java.util.UUID;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class FindUserByIdUseCaseImpl implements FindUserByIdUseCase {

  private final UserRepository userRepository;

  public FindUserByIdUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User execute(UUID id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("Usuário com ID: " + id + " não encontrado"));
  }
}