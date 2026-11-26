package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all;

import java.util.List;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class ListAllUsersUseCaseImpl implements ListAllUsersUseCase {

  private final UserRepository userRepository;

  public ListAllUsersUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public List<User> execute() {
    return userRepository.findAll();
  }
}