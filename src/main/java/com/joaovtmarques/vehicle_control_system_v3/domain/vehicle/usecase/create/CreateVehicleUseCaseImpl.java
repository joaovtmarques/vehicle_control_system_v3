package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.LicensePlateAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

public class CreateVehicleUseCaseImpl implements CreateVehicleUseCase {

  private final VehicleRepository vehicleRepository;
  private final UserRepository userRepository;

  public CreateVehicleUseCaseImpl(VehicleRepository vehicleRepository, UserRepository userRepository) {
    this.vehicleRepository = vehicleRepository;
    this.userRepository = userRepository;
  }

  @Override
  public Vehicle execute(CreateVehicleCommand command) {
    if (command.userId() == null || userRepository.findById(command.userId()).isEmpty()) {
      throw new UserNotFoundException(
          "Militar não encontrado. Complete o cadastro do perfil antes de cadastrar um veículo.");
    }

    String sanitizedPlate = Vehicle.sanitizeAndValidatePlate(command.licensePlate());

    if (vehicleRepository.findByLicensePlate(sanitizedPlate).isPresent()) {
      throw new LicensePlateAlreadyRegisteredException("A placa '" + sanitizedPlate + "' já está cadastrada.");
    }

    Vehicle vehicle = command.toModel();
    return vehicleRepository.save(vehicle);
  }
}