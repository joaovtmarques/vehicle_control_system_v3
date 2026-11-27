package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.UnauthorizedVehicleOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class DeleteVehicleByIdUseCaseImpl implements DeleteVehicleByIdUseCase {

  private final VehicleRepository vehicleRepository;
  private final UserRepository userRepository;

  public DeleteVehicleByIdUseCaseImpl(VehicleRepository vehicleRepository, UserRepository userRepository) {
    this.vehicleRepository = vehicleRepository;
    this.userRepository = userRepository;
  }

  @Override
  public void execute(DeleteVehicleCommand command) {
    Vehicle existingVehicle = vehicleRepository.findById(command.vehicleId())
        .orElseThrow(
            () -> new VehicleNotFoundException("Veículo com o id " + command.vehicleId() + " não encontrado."));

    if (!command.hasAdminPrivileges()) {
      User owner = userRepository.findById(existingVehicle.getUserId())
          .orElseThrow(() -> new UserNotFoundException("Proprietário do veículo não encontrado."));

      if (command.requesterAuthUserId() == null || !command.requesterAuthUserId().equals(owner.getAuthUserId())) {
        throw new UnauthorizedVehicleOperationException(
            "Você não tem permissão para excluir o veículo de outro militar.");
      }
    }

    vehicleRepository.deleteById(command.vehicleId());
  }

}