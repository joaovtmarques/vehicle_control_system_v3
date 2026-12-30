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
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FindUserByCpfUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private FindUserByCpfUseCaseImpl findUserByCpfUseCase;

  @Test
  @DisplayName("Deve sanitizar CPF e retornar o usuário quando authUserId corresponder ao usuário autenticado")
  void shouldReturnUserWhenCpfMatchesAuthenticatedUser() {
    UUID localUserId = UUID.randomUUID();
    UUID authUserId = UUID.randomUUID();
    User user = User.restore(localUserId, authUserId, authUserId, "João", "Marques", Rank.SGT_3,
        "12345678900", MilitaryOrganization.BATALHAO_INFANTARIA);
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(user));

    Optional<User> result = findUserByCpfUseCase.execute(new FindUserByCpfQuery(authUserId, "123.456.789-00"));

    assertTrue(result.isPresent());
    assertEquals(localUserId, result.get().getId());
    assertEquals(authUserId, result.get().getAuthUserId());
  }

  @Test
  @DisplayName("Deve retornar o usuário pré-cadastrado por admin (authUserId nulo) para permitir vínculo")
  void shouldReturnUserWhenPreRegisteredWithoutAuthUserId() {
    UUID localUserId = UUID.randomUUID();
    UUID loggedAuthUserId = UUID.randomUUID();
    User preRegistered = User.restore(localUserId, null, UUID.randomUUID(), "João", "Marques", Rank.CB,
        "12345678900", MilitaryOrganization.BATALHAO_INFANTARIA);
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(preRegistered));

    Optional<User> result = findUserByCpfUseCase.execute(new FindUserByCpfQuery(loggedAuthUserId, "123.456.789-00"));

    assertTrue(result.isPresent());
    assertEquals(localUserId, result.get().getId());
  }

  @Test
  @DisplayName("Deve lançar CpfAlreadyRegisteredException quando o CPF encontrado pertence a outro authUserId")
  void shouldThrowWhenCpfBelongsToAnotherUser() {
    UUID loggedAuthUserId = UUID.randomUUID();
    UUID ownerAuthUserId = UUID.randomUUID();
    User otherUser = User.restore(UUID.randomUUID(), ownerAuthUserId, ownerAuthUserId, "Outro", "Silva", Rank.CB,
        "12345678900", MilitaryOrganization.CIA_PREC);
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(otherUser));

    assertThrows(CpfAlreadyRegisteredException.class,
        () -> findUserByCpfUseCase.execute(new FindUserByCpfQuery(loggedAuthUserId, "123.456.789-00")));
  }

  @Test
  @DisplayName("Deve retornar Optional.empty quando CPF ainda não existe na base")
  void shouldReturnEmptyWhenCpfNotFound() {
    UUID loggedAuthUserId = UUID.randomUUID();
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.empty());

    Optional<User> result = findUserByCpfUseCase.execute(new FindUserByCpfQuery(loggedAuthUserId, "123.456.789-00"));

    assertTrue(result.isEmpty());
  }
}