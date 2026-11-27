package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create;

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

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.CpfAlreadyRegisteredException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserProfileAlreadyExistsException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private CreateUserUseCaseImpl createUserUseCase;

  @Test
  @DisplayName("Deve criar e salvar usuário self-service quando authUserId e CPF estiverem disponíveis")
  void shouldCreateSelfServiceUserSuccessfully() {
    UUID authUserId = UUID.randomUUID();
    var command = new CreateUserCommand(authUserId, "João Marques", "Marques", "123.456.789-00", "COMANDO_BRIGADA");

    when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.empty());
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User created = createUserUseCase.execute(command);

    assertNotNull(created);
    assertEquals(authUserId, created.getAuthUserId());
    assertEquals("12345678900", created.getCpf());
    assertEquals(MilitaryOrganization.COMANDO_BRIGADA, created.getMilitaryOrganization());
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  @DisplayName("Deve criar usuário administrativo (authUserId nulo) quando CPF estiver disponível")
  void shouldCreateAdminOnboardedUserWithoutAuthUserId() {
    var command = new CreateUserCommand(null, "Comandante Silva", "Cel Silva", "987.654.321-00", "BATALHAO_INFANTARIA");

    when(userRepository.findByCpf("98765432100")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User created = createUserUseCase.execute(command);

    assertNotNull(created);
    assertNull(created.getAuthUserId());
    assertEquals("98765432100", created.getCpf());
    verify(userRepository, never()).findByAuthUserId(any());
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  @DisplayName("Deve vincular authUserId se o CPF já existia sem conta vinculada (cadastrado antes por admin)")
  void shouldLinkAuthUserIdWhenExistingProfileHasNoAuthAccount() {
    UUID localUserId = UUID.randomUUID();
    UUID newAuthUserId = UUID.randomUUID();
    User preRegisteredUser = User.restore(localUserId, null, "Silva", "Ten Silva", "12345678900",
        MilitaryOrganization.BASE_ADM);

    var command = new CreateUserCommand(newAuthUserId, "Carlos Silva", "1º Ten Silva", "123.456.789-00", "CIA_PREC");

    when(userRepository.findByAuthUserId(newAuthUserId)).thenReturn(Optional.empty());
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(preRegisteredUser));
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User linked = createUserUseCase.execute(command);

    assertEquals(localUserId, linked.getId());
    assertEquals(newAuthUserId, linked.getAuthUserId());
    assertEquals("Carlos Silva", linked.getName());
    assertEquals(MilitaryOrganization.CIA_PREC, linked.getMilitaryOrganization());
    verify(userRepository, times(1)).save(preRegisteredUser);
  }

  @Test
  @DisplayName("Deve bloquear criação se o authUserId do JWT já possuir perfil cadastrado")
  void shouldThrowWhenAuthUserIdAlreadyExists() {
    UUID authUserId = UUID.randomUUID();
    var command = new CreateUserCommand(authUserId, "João Marques", "Marques", "123.456.789-00", "BASE_ADM");
    User existing = User.restore(UUID.randomUUID(), authUserId, "João Marques", "Marques", "12345678900",
        MilitaryOrganization.BASE_ADM);

    when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.of(existing));

    assertThrows(UserProfileAlreadyExistsException.class, () -> createUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve bloquear criação se o CPF já estiver vinculado a outra conta")
  void shouldThrowWhenCpfAlreadyExistsWithAnotherAccount() {
    UUID authUserId = UUID.randomUUID();
    UUID anotherAuthUserId = UUID.randomUUID();
    var command = new CreateUserCommand(authUserId, "João Marques", "Marques", "123.456.789-00",
        "COMPANHIA_COMUNICACOES");
    User existingByCpf = User.restore(UUID.randomUUID(), anotherAuthUserId, "Outro Militar", "Silva", "12345678900",
        MilitaryOrganization.COMPANHIA_COMANDO);

    when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.empty());
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(existingByCpf));

    assertThrows(CpfAlreadyRegisteredException.class, () -> createUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }
}