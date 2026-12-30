package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create;

import java.util.Optional;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.CpfAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserProfileAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class CreateUserUseCaseImpl implements CreateUserUseCase {

  private final UserRepository userRepository;

  public CreateUserUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User execute(CreateUserCommand command) {
    if (command.authUserId() != null && userRepository.findByAuthUserId(command.authUserId()).isPresent()) {
      throw new UserProfileAlreadyExistsException("Esta conta de autenticação já possui um perfil militar vinculado.");
    }

    String sanitizedCpf = User.sanitizeAndValidateCpf(command.cpf());
    Optional<User> existingByCpf = userRepository.findByCpf(sanitizedCpf);

    if (existingByCpf.isPresent()) {
      User existingUser = existingByCpf.get();

      if (command.authUserId() != null && existingUser.getAuthUserId() == null) {
        existingUser.linkAuthAccount(command.authUserId());
        existingUser.updateMilitaryInfo(
            command.name(),
            command.warName(),
            Rank.fromString(command.rank()),
            MilitaryOrganization.fromString(command.militaryOrganization()));
        return userRepository.save(existingUser);
      }

      throw new CpfAlreadyRegisteredException("Este CPF já está cadastrado no sistema.");
    }

    User user = command.toModel();
    return userRepository.save(user);
  }
}