package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class CreateBadgeUseCaseImpl implements CreateBadgeUseCase {

  private final BadgeRepository badgeRepository;
  private final VehicleRepository vehicleRepository;
  private final UserRepository userRepository;

  public CreateBadgeUseCaseImpl(
      BadgeRepository badgeRepository,
      VehicleRepository vehicleRepository,
      UserRepository userRepository) {
    this.badgeRepository = badgeRepository;
    this.vehicleRepository = vehicleRepository;
    this.userRepository = userRepository;
  }

  @Override
  public Badge execute(CreateBadgeCommand command) {
    userRepository.findById(command.userId())
        .orElseThrow(() -> new UserNotFoundException("Militar proprietário não encontrado."));

    Vehicle vehicle = vehicleRepository.findById(command.vehicleId())
        .orElseThrow(() -> new VehicleNotFoundException("Veículo não encontrado."));

    if (!vehicle.getUserId().equals(command.userId())) {
      throw new InvalidBadgeDataException("O veículo informado não pertence a este militar.");
    }

    if (badgeRepository.findByVehicleId(command.vehicleId()).isPresent()) {
      throw new BadgeAlreadyExistsException("Já existe um selo cadastrado ou em análise para este veículo.");
    }

    Integer nextNumber = badgeRepository.findMaxBadgeNumber() + 1;
    Badge badge = Badge.create(command.vehicleId(), command.userId(), command.createdByAuthUserId(), nextNumber);
    return badgeRepository.save(badge);
  }
}