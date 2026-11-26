package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.CpfAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FindUserByCpfUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private FindUserByCpfUseCaseImpl findUserByCpfUseCase;

  @Test
  @DisplayName("Deve sanitizar CPF e retornar o usuário quando pertencer ao mesmo usuário autenticado")
  void shouldReturnUserWhenCpfMatchesAuthenticatedUser() {
    UUID userId = UUID.randomUUID();
    User user = User.restore(userId, "João", "Marques", "12345678900", MilitaryOrganization.BATALHAO_INFANTARIA);
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(user));

    Optional<User> result = findUserByCpfUseCase.execute(new FindUserByCpfQuery(userId, "123.456.789-00"));

    assertTrue(result.isPresent());
    assertEquals(userId, result.get().getId());
  }

  @Test
  @DisplayName("Deve lançar CpfAlreadyRegisteredException quando o CPF encontrado pertence a outro userId")
  void shouldThrowWhenCpfBelongsToAnotherUser() {
    UUID loggedUserId = UUID.randomUUID();
    UUID ownerUserId = UUID.randomUUID();
    User otherUser = User.restore(ownerUserId, "Outro", "Silva", "12345678900", MilitaryOrganization.CIA_PREC);
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(otherUser));

    assertThrows(CpfAlreadyRegisteredException.class,
        () -> findUserByCpfUseCase.execute(new FindUserByCpfQuery(loggedUserId, "123.456.789-00")));
  }

  @Test
  @DisplayName("Deve retornar Optional.empty quando CPF ainda não existe na base")
  void shouldReturnEmptyWhenCpfNotFound() {
    UUID loggedUserId = UUID.randomUUID();
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.empty());

    Optional<User> result = findUserByCpfUseCase.execute(new FindUserByCpfQuery(loggedUserId, "123.456.789-00"));

    assertTrue(result.isEmpty());
  }
}