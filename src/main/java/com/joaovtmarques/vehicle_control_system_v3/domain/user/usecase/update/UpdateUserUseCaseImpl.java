package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class UpdateUserUseCaseImpl implements UpdateUserUseCase {

  private final UserRepository userRepository;

  public UpdateUserUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User execute(UpdateUserCommand command) {
    User existingUser = userRepository.findById(command.userId())
        .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado para atualização."));

    Rank rank = Rank.fromString(command.rank());
    MilitaryOrganization organization = MilitaryOrganization.fromString(command.militaryOrganization());

    existingUser.updateMilitaryInfo(command.name(), command.warName(), rank, organization);

    return userRepository.save(existingUser);
  }
}