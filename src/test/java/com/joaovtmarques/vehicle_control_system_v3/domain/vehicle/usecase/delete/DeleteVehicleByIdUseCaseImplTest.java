package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete;

import static org.junit.jupiter.api.Assertions.*;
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
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.UnauthorizedVehicleOperationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class DeleteVehicleByIdUseCaseImplTest {

  @Mock
  private VehicleRepository vehicleRepository;

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private DeleteVehicleByIdUseCaseImpl deleteVehicleUseCase;

  @Test
  @DisplayName("Deve permitir que o próprio proprietário exclua seu veículo")
  void shouldAllowOwnerToDeleteOwnVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();

    Vehicle vehicle = Vehicle.restore(vehicleId, ownerId, "ABC1234", "Onix", VehicleType.CAR, "Branco");
    User owner = User.restore(
        ownerId,
        authUserId,
        authUserId,
        "João",
        "Marques",
        Rank.SGT_3,
        "12345678900",
        MilitaryOrganization.BASE_ADM);

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    deleteVehicleUseCase.execute(new DeleteVehicleCommand(vehicleId, authUserId, false));

    verify(vehicleRepository, times(1)).deleteById(vehicleId);
  }

  @Test
  @DisplayName("Deve permitir que ADMIN/SARGENTEANTE exclua qualquer veículo")
  void shouldAllowAdminToDeleteAnyVehicle() {
    UUID vehicleId = UUID.randomUUID();
    Vehicle vehicle = Vehicle.restore(vehicleId, UUID.randomUUID(), "ABC1234", "Onix", VehicleType.CAR, "Branco");

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));

    deleteVehicleUseCase.execute(new DeleteVehicleCommand(vehicleId, UUID.randomUUID(), true));

    verify(vehicleRepository, times(1)).deleteById(vehicleId);
  }

  @Test
  @DisplayName("Deve bloquear exclusão quando usuário comum tenta deletar veículo de terceiro")
  void shouldThrowWhenNonAdminDeletesAnotherUsersVehicle() {
    UUID vehicleId = UUID.randomUUID();
    UUID ownerId = UUID.randomUUID();
    UUID ownerAuthId = UUID.randomUUID();
    Vehicle vehicle = Vehicle.restore(vehicleId, ownerId, "ABC1234", "Onix", VehicleType.CAR, "Branco");
    User owner = User.restore(
        ownerId,
        ownerAuthId,
        ownerAuthId,
        "Outro",
        "Silva",
        Rank.CB,
        "12345678900",
        MilitaryOrganization.PEL_PE);

    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
    when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

    assertThrows(UnauthorizedVehicleOperationException.class,
        () -> deleteVehicleUseCase.execute(new DeleteVehicleCommand(vehicleId, UUID.randomUUID(), false)));
    verify(vehicleRepository, never()).deleteById(any());
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException quando veículo não existir")
  void shouldThrowWhenVehicleNotFound() {
    UUID vehicleId = UUID.randomUUID();
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class,
        () -> deleteVehicleUseCase.execute(new DeleteVehicleCommand(vehicleId, UUID.randomUUID(), true)));
    verify(vehicleRepository, never()).deleteById(any());
  }
}