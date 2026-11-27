package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf;

import java.util.Optional;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.CpfAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

public class FindUserByCpfUseCaseImpl implements FindUserByCpfUseCase {

  private final UserRepository userRepository;

  public FindUserByCpfUseCaseImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public Optional<User> execute(FindUserByCpfQuery query) {
    String sanitizedCpf = User.sanitizeAndValidateCpf(query.cpf());
    Optional<User> userOpt = userRepository.findByCpf(sanitizedCpf);

    if (userOpt.isPresent()) {
      User found = userOpt.get();
      if (found.getAuthUserId() != null && !found.getAuthUserId().equals(query.authenticatedUserId())) {
        throw new CpfAlreadyRegisteredException("Este CPF já está vinculado a outra conta.");
      }
    }

    return userOpt;
  }
}