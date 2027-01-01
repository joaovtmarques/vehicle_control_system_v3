package com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.InvalidBadgeDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.Badge;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.model.BadgeStatus;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.VehicleNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.Vehicle;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class CreateBadgeUseCaseImplTest {

  @Mock
  private BadgeRepository badgeRepository;

  @Mock
  private VehicleRepository vehicleRepository;

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private CreateBadgeUseCaseImpl createBadgeUseCase;

  @Test
  @DisplayName("Deve criar selo com status PENDING e próximo badgeNumber sequencial")
  void shouldCreateBadgeSuccessfully() {
    UUID userId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();
    UUID operatorId = UUID.randomUUID();

    User user = User.restore(userId, null, operatorId, "Silva", "Cel Silva", Rank.CEL, "12345678900",
        MilitaryOrganization.COMANDO_BRIGADA);
    Vehicle vehicle = Vehicle.restore(vehicleId, userId, "ABC1D23", "Corolla", VehicleType.CAR, "Preto");

    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
    when(badgeRepository.findByVehicleId(vehicleId)).thenReturn(Optional.empty());
    when(badgeRepository.findMaxBadgeNumber()).thenReturn(5);
    when(badgeRepository.save(any(Badge.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Badge created = createBadgeUseCase.execute(new CreateBadgeCommand(vehicleId, userId, operatorId));

    assertNotNull(created);
    assertEquals(BadgeStatus.PENDING, created.getStatus());
    assertEquals(6, created.getBadgeNumber());
    assertEquals(vehicleId, created.getVehicleId());
    assertEquals(userId, created.getUserId());
    assertEquals(operatorId, created.getCreatedByAuthUserId());
    verify(badgeRepository, times(1)).save(any(Badge.class));
  }

  @Test
  @DisplayName("Deve lançar UserNotFoundException se o militar não existir")
  void shouldThrowWhenUserNotFound() {
    UUID userId = UUID.randomUUID();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class,
        () -> createBadgeUseCase.execute(new CreateBadgeCommand(UUID.randomUUID(), userId, UUID.randomUUID())));
    verify(badgeRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar VehicleNotFoundException se o veículo não existir")
  void shouldThrowWhenVehicleNotFound() {
    UUID userId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();
    User user = User.restore(userId, null, UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900",
        MilitaryOrganization.BASE_ADM);

    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

    assertThrows(VehicleNotFoundException.class,
        () -> createBadgeUseCase.execute(new CreateBadgeCommand(vehicleId, userId, UUID.randomUUID())));
  }

  @Test
  @DisplayName("Deve lançar InvalidBadgeDataException se o veículo não pertencer ao militar informado")
  void shouldThrowWhenVehicleBelongsToAnotherUser() {
    UUID userId = UUID.randomUUID();
    UUID anotherUserId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();

    User user = User.restore(userId, null, UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900",
        MilitaryOrganization.BASE_ADM);
    Vehicle vehicle = Vehicle.restore(vehicleId, anotherUserId, "ABC1234", "Gol", VehicleType.CAR, "Branco");

    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));

    assertThrows(InvalidBadgeDataException.class,
        () -> createBadgeUseCase.execute(new CreateBadgeCommand(vehicleId, userId, UUID.randomUUID())));
  }

  @Test
  @DisplayName("Deve lançar BadgeAlreadyExistsException se já existir selo para o veículo")
  void shouldThrowWhenBadgeAlreadyExistsForVehicle() {
    UUID userId = UUID.randomUUID();
    UUID vehicleId = UUID.randomUUID();

    User user = User.restore(userId, null, UUID.randomUUID(), "Silva", "Silva", Rank.CB, "12345678900",
        MilitaryOrganization.BASE_ADM);
    Vehicle vehicle = Vehicle.restore(vehicleId, userId, "ABC1234", "Gol", VehicleType.CAR, "Branco");
    Badge existing = Badge.create(vehicleId, userId, UUID.randomUUID(), 1);

    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
    when(badgeRepository.findByVehicleId(vehicleId)).thenReturn(Optional.of(existing));

    assertThrows(BadgeAlreadyExistsException.class,
        () -> createBadgeUseCase.execute(new CreateBadgeCommand(vehicleId, userId, UUID.randomUUID())));
    verify(badgeRepository, never()).save(any());
  }
}