package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.LicensePlateAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.UnauthorizedVehicleOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class UpdateVehicleUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private UpdateVehicleUseCaseImpl updateVehicleUseCase;

  @Test
  @DisplayName("Deve permitir que o próprio dono atualize seu veículo mantendo a mesma placa")
  void shouldAllowOwnerToUpdateOwnVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID localUserId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();

    Vehicle existingVehicle = Vehicle.restore(vehicleId, localUserId, "ABC1234", "Gol", VehicleType.CAR, "Branco");
    User owner = User.restore(
        localUserId,
        authUserId,
        authUserId,
        "João",
        "Marques",
        Rank.SGT_3,
        "12345678900",
        MilitaryOrganization.BATALHAO_INFANTARIA);

    var command = new UpdateVehicleCommand(vehicleId, authUserId, false, "abc-1234", "VW Gol 1.6", "Prata", "CAR");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(existingVehicle));
    when(userRepository.findById(localUserId)).thenReturn(Optional.of(owner));
    when(vehicleRepository.findByLicensePlate("ABC1234")).thenReturn(Optional.of(existingVehicle));
    when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Vehicle updated = updateVehicleUseCase.execute(command);

    assertEquals(vehicleId, updated.getId());
    assertEquals("ABC1234", updated.getLicensePlate());
    assertEquals("VW Gol 1.6", updated.getModel());
    assertEquals("Prata", updated.getColor());
    verify(vehicleRepository, times(1)).save(existingVehicle);
  }

  @Test
  @DisplayName("Deve permitir que ADMIN/SARGENTEANTE atualize veículo de terceiro sem conta no auth-service")
  void shouldAllowAdminToUpdateAnyVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID commanderId = UUID.randomUUID();
    UUID adminAuthId = UUID.randomUUID();

    Vehicle existingVehicle = Vehicle.restore(vehicleId, commanderId, "ABC1234", "Corolla", VehicleType.CAR, "Preto");
    var command = new UpdateVehicleCommand(vehicleId, adminAuthId, true, "XYZ9K88", "Toyota Corolla", "Preto", "CAR");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(existingVehicle));
    when(vehicleRepository.findByLicensePlate("XYZ9K88")).thenReturn(Optional.empty());
    when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Vehicle updated = updateVehicleUseCase.execute(command);

    assertEquals("XYZ9K88", updated.getLicensePlate());
    verify(userRepository, never()).findById(any());
    verify(vehicleRepository, times(1)).save(existingVehicle);
  }

  @Test
  @DisplayName("Deve bloquear usuário comum que tente alterar veículo de outro militar")
  void shouldThrowWhenNonAdminUpdatesAnotherUsersVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID ownerAuthId = UUID.randomUUID();
    UUID intruderAuthId = UUID.randomUUID();

    Vehicle existingVehicle = Vehicle.restore(vehicleId, ownerId, "ABC1234", "Corolla", VehicleType.CAR, "Preto");
    User owner = User.restore(
        ownerId,
        ownerAuthId,
        ownerAuthId,
        "Outro",
        "Silva",
        Rank.CB,
        "12345678900",
        MilitaryOrganization.CIA_PREC);

    var command = new UpdateVehicleCommand(vehicleId, intruderAuthId, false, "ABC1234", "Corolla", "Azul", "CAR");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(existingVehicle));
    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    assertThrows(UnauthorizedVehicleOperationException.class, () -> updateVehicleUseCase.execute(command));
    verify(vehicleRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar exceção se a nova placa já pertencer a outro veículo")
  void shouldThrowWhenNewPlateBelongsToAnotherVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID anotherVehicleId = UUID.randomUUID();
    UUID adminAuthId = UUID.randomUUID();

    Vehicle existingVehicle = Vehicle.restore(vehicleId, UUID.randomUUID(), "ABC1234", "Gol", VehicleType.CAR,
        "Branco");
    Vehicle otherVehicle = Vehicle.restore(anotherVehicleId, UUID.randomUUID(), "XYZ9999", "Civic", VehicleType.CAR,
        "Preto");

    var command = new UpdateVehicleCommand(vehicleId, adminAuthId, true, "XYZ9999", "Gol", "Branco", "CAR");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(existingVehicle));
    when(vehicleRepository.findByLicensePlate("XYZ9999")).thenReturn(Optional.of(otherVehicle));

    assertThrows(LicensePlateAlreadyRegisteredException.class, () -> updateVehicleUseCase.execute(command));
    verify(vehicleRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException quando veículo não existir")
  void shouldThrowWhenVehicleNotFound() {
    UUID vehicleId = UUID.randomUUID();
    var command = new UpdateVehicleCommand(vehicleId, UUID.randomUUID(), true, "ABC1234", "Gol", "Branco", "CAR");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class, () -> updateVehicleUseCase.execute(command));
    verify(vehicleRepository, never()).save(any());
  }
}