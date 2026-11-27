package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidMilitaryOrganizationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UpdateUserUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private UpdateUserUseCaseImpl updateUserUseCase;

  @Test
  @DisplayName("Deve atualizar nome, nome de guerra e OM mantendo ID e CPF inalterados")
  void shouldUpdateUserSuccessfully() {
    UUID userId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();
    User existingUser = User.restore(
        userId,
        authUserId,
        "João Marques",
        "Marques",
        "12345678900",
        MilitaryOrganization.COMPANHIA_COMANDO);

    var command = new UpdateUserCommand(
        userId,
        "João Vitor Marques",
        "Sgt Marques",
        "CIA_PREC");

    when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User updatedUser = updateUserUseCase.execute(command);

    assertEquals(userId, updatedUser.getId());
    assertEquals(authUserId, updatedUser.getAuthUserId());
    assertEquals("12345678900", updatedUser.getCpf());
    assertEquals("João Vitor Marques", updatedUser.getName());
    assertEquals("Sgt Marques", updatedUser.getWarName());
    assertEquals(MilitaryOrganization.CIA_PREC, updatedUser.getMilitaryOrganization());
    verify(userRepository, times(1)).save(existingUser);
  }

  @Test
  @DisplayName("Deve lançar UserNotFoundException se o usuário não existir")
  void shouldThrowWhenUserNotFound() {
    UUID userId = UUID.randomUUID();
    var command = new UpdateUserCommand(userId, "João Vitor", "Marques", "BASE_ADM");

    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> updateUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar exceção e não salvar se a nova Organização Militar for inválida")
  void shouldThrowWhenMilitaryOrganizationIsInvalid() {
    UUID userId = UUID.randomUUID();
    User existingUser = User.restore(userId, null, "João", "Marques", "12345678900", MilitaryOrganization.BASE_ADM);
    var command = new UpdateUserCommand(userId, "João Vitor", "Marques", "OM_INVALIDA");

    when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

    assertThrows(InvalidMilitaryOrganizationException.class, () -> updateUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve lançar exceção e não salvar se o novo nome ou nome de guerra estiverem em branco")
  void shouldThrowWhenNewDataIsBlank() {
    UUID userId = UUID.randomUUID();
    User existingUser = User.restore(userId, null, "João", "Marques", "12345678900", MilitaryOrganization.BASE_ADM);
    var command = new UpdateUserCommand(userId, "   ", "Marques", "BASE_ADM");

    when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

    assertThrows(InvalidUserDataException.class, () -> updateUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }
}