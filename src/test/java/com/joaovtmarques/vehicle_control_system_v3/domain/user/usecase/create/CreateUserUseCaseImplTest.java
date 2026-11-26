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
  @DisplayName("Deve criar e salvar usuário quando ID e CPF estiverem disponíveis")
  void shouldCreateUserSuccessfully() {
    UUID userId = UUID.randomUUID();
    var command = new CreateUserCommand(userId, "João Marques", "Marques", "123.456.789-00", "COMANDO_BRIGADA");

    when(userRepository.findById(userId)).thenReturn(Optional.empty());
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    User created = createUserUseCase.execute(command);

    assertNotNull(created);
    assertEquals(userId, created.getId());
    assertEquals("12345678900", created.getCpf());
    assertEquals(MilitaryOrganization.COMANDO_BRIGADA, created.getMilitaryOrganization());
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  @DisplayName("Deve bloquear criação se o userId do JWT já possuir perfil cadastrado")
  void shouldThrowWhenUserIdAlreadyExists() {
    UUID userId = UUID.randomUUID();
    var command = new CreateUserCommand(userId, "João Marques", "Marques", "123.456.789-00", "BASE_ADM");
    User existing = User.restore(userId, "João Marques", "Marques", "12345678900", MilitaryOrganization.BASE_ADM);

    when(userRepository.findById(userId)).thenReturn(Optional.of(existing));

    assertThrows(UserProfileAlreadyExistsException.class, () -> createUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }

  @Test
  @DisplayName("Deve bloquear criação se o CPF já estiver vinculado a outra conta")
  void shouldThrowWhenCpfAlreadyExists() {
    UUID userId = UUID.randomUUID();
    UUID anotherUserId = UUID.randomUUID();
    var command = new CreateUserCommand(userId, "João Marques", "Marques", "123.456.789-00", "COMPANHIA_COMUNICACOES");
    User existingByCpf = User.restore(anotherUserId, "Outro Militar", "Silva", "12345678900",
        MilitaryOrganization.COMPANHIA_COMANDO);

    when(userRepository.findById(userId)).thenReturn(Optional.empty());
    when(userRepository.findByCpf("12345678900")).thenReturn(Optional.of(existingByCpf));

    assertThrows(CpfAlreadyRegisteredException.class, () -> createUserUseCase.execute(command));
    verify(userRepository, never()).save(any());
  }
}