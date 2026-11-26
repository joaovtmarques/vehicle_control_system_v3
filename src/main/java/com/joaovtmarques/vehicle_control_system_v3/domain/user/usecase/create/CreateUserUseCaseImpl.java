package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.CpfAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserProfileAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class CreateUserUseCaseImpl implements CreateUserUseCase {

  private final UserRepository userRepository;

  public CreateUserUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User execute(CreateUserCommand command) {
    if (userRepository.findById(command.id()).isPresent()) {
      throw new UserProfileAlreadyExistsException("O perfil militar deste usuário já foi cadastrado.");
    }

    if (userRepository.findByCpf(command.cpf()).isPresent()) {
      throw new CpfAlreadyRegisteredException("Este CPF já está cadastrado no sistema.");
    }

    User user = command.toModel();
    return userRepository.save(user);
  }
}
