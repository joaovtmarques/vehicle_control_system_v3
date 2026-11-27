package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.LicensePlateAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.UnauthorizedVehicleOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class UpdateVehicleUseCaseImpl implements UpdateVehicleUseCase {

  private final VehicleRepository vehicleRepository;
  private final UserRepository userRepository;

  public UpdateVehicleUseCaseImpl(VehicleRepository vehicleRepository, UserRepository userRepository) {
    this.vehicleRepository = vehicleRepository;
    this.userRepository = userRepository;
  }

  @Override
  public Vehicle execute(UpdateVehicleCommand command) {
    Vehicle existingVehicle = vehicleRepository.findById(command.id())
        .orElseThrow(() -> new VehicleNotFoundException("Veículo com o ID " + command.id() + " não encontrado."));

    if (!command.hasAdminPrivileges()) {
      User owner = userRepository.findById(existingVehicle.getUserId())
          .orElseThrow(() -> new UserNotFoundException("Proprietário do veículo não encontrado."));

      if (command.requesterAuthUserId() == null || !command.requesterAuthUserId().equals(owner.getAuthUserId())) {
        throw new UnauthorizedVehicleOperationException(
            "Você não tem permissão para alterar o veículo de outro militar.");
      }
    }

    String sanitizedPlate = Vehicle.sanitizeAndValidatePlate(command.licensePlate());

    vehicleRepository.findByLicensePlate(sanitizedPlate)
        .filter(found -> !found.getId().equals(existingVehicle.getId()))
        .ifPresent(found -> {
          throw new LicensePlateAlreadyRegisteredException(
              "A placa '" + sanitizedPlate + "' já está vinculada a outro veículo.");
        });

    existingVehicle.updateInfo(
        sanitizedPlate,
        command.model(),
        VehicleType.fromString(command.type()),
        command.color());

    return vehicleRepository.save(existingVehicle);
  }
}