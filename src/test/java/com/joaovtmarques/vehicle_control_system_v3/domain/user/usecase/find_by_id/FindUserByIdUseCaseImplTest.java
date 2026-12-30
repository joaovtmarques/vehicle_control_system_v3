package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FindUserByIdUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private FindUserByIdUseCaseImpl findUserByIdUseCase;

  @Test
  @DisplayName("Deve retornar o usuário quando o ID existir")
  void shouldReturnUserWhenIdExists() {
    UUID userId = UUID.randomUUID();
    User existingUser = User.restore(
        userId,
        UUID.randomUUID(),
        UUID.randomUUID(),
        "João Vitor Marques",
        "Marques",
        Rank.SGT_3,
        "12345678900",
        MilitaryOrganization.COMANDO_BRIGADA);

    when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

    User result = findUserByIdUseCase.execute(userId);

    assertNotNull(result);
    assertEquals(userId, result.getId());
    assertEquals("Marques", result.getWarName());
    verify(userRepository, times(1)).findById(userId);
  }

  @Test
  @DisplayName("Deve lançar UserNotFoundException quando o ID não existir")
  void shouldThrowExceptionWhenIdDoesNotExist() {
    UUID userId = UUID.randomUUID();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> findUserByIdUseCase.execute(userId));
    verify(userRepository, times(1)).findById(userId);
  }
}