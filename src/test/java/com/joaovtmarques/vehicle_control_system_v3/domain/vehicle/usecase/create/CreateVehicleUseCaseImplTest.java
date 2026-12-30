package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.LicensePlateAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class CreateVehicleUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private CreateVehicleUseCaseImpl createVehicleUseCase;

  @Test
  @DisplayName("Deve cadastrar veículo com sucesso mesmo para militar sem conta no auth-service (authUserId nulo)")
  void shouldCreateVehicleForPreRegisteredMilitaryUser() {
    UUID localUserId = UUID.randomUUID();
    UUID adminAuthUserId = UUID.randomUUID();
    User commander = User.restore(
        localUserId,
        null,
        adminAuthUserId,
        "Comandante Silva",
        "Cel Silva",
        Rank.CEL,
        "12345678900",
        MilitaryOrganization.COMANDO_BRIGADA);
    var command = new CreateVehicleCommand(localUserId, "abc-1d23", "Toyota Hilux", "Prata", "CAR");

    when(userRepository.findById(localUserId)).thenReturn(Optional.of(commander));
    when(vehicleRepository.findByLicensePlate("ABC1D23")).thenReturn(Optional.empty());
    when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Vehicle created = createVehicleUseCase.execute(command);

    assertNotNull(created);
    assertEquals(localUserId, created.getUserId());
    assertEquals("ABC1D23", created.getLicensePlate());
    assertEquals(VehicleType.CAR, created.getType());
    verify(vehicleRepository, times(1)).save(any(Vehicle.class));
  }

  @Test
  @DisplayName("Deve lançar UserNotFoundException se o militar proprietário não existir")
  void shouldThrowWhenUserDoesNotExist() {
    UUID userId = UUID.randomUUID();
    var command = new CreateVehicleCommand(userId, "ABC1234", "Onix", "Branco", "CAR");

    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> createVehicleUseCase.execute(command));
    verify(vehicleRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar LicensePlateAlreadyRegisteredException se a placa já estiver cadastrada")
  void shouldThrowWhenLicensePlateAlreadyExists() {
    UUID userId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();
    User owner = User.restore(
        userId,
        authUserId,
        authUserId,
        "João",
        "Marques",
        Rank.SGT_3,
        "12345678900",
        MilitaryOrganization.BATALHAO_INFANTARIA);
    Vehicle existingVehicle = Vehicle.restore(UUID.randomUUID(), userId, "ABC1234", "Gol", VehicleType.CAR, "Preto");
    var command = new CreateVehicleCommand(userId, "abc-1234", "Onix", "Branco", "CAR");

    when(userRepository.findById(userId)).thenReturn(Optional.of(owner));
    when(vehicleRepository.findByLicensePlate("ABC1234")).thenReturn(Optional.of(existingVehicle));

    assertThrows(LicensePlateAlreadyRegisteredException.class, () -> createVehicleUseCase.execute(command));
    verify(vehicleRepository, never()).save(any());
  }
}